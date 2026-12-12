package org.bingo4.Structures.AnchorPoints;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import org.bingo4.Bingo4;
import org.bingo4.MainMenuUI.Map.WorldMapRenderer;
import org.bingo4.Persistence.WorldDownloader;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Teams.Team;
import org.bingo4.Teams.TeamUtil;
import org.bingo4.Utility.DisplayUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.TextDisplay;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

/**
 * Owns the static AnchorWorld and pastes one physical AnchorBox schematic for each team.
 * The world itself is downloaded once from AscensionWorlds/anchor/world. Its terrain is
 * intentionally not used as a template: the boxes are pasted into this blank world.
 *
 * The schematic must contain exactly AnchorBox.GRID_SIZE^2 sponge blocks (the map marker grid)
 * and exactly one white carpet block (the player spawn point).
 */
public final class AnchorWorld {

    public static final String WORLD_NAME = "anchor_world-";
    public static final String BOX_ID_KEY = "anchor_box_id";

    private static final String SCHEMATIC_NAME = "voidbox.schem";
    private static final String SCHEMATIC_PATH = "./plugins/Ascension/Structures/" + SCHEMATIC_NAME;

    private static final int START_X = -64;
    private static final int START_Y = 256;
    private static final int START_Z = 0;

    public static final int BOX_GAP = 128;

    private static Clipboard cachedClipboard;

    private final Bingo4 plugin = Bingo4.getInstance();
    private final World world;
    private final Location startingLocation;
    private final Map<Team, AnchorBox> teamAnchorBoxMap = new HashMap<>();
    private final Map<UUID, AnchorBox> anchorBoxesById = new HashMap<>();
    private final List<Location> boxOrigins = new ArrayList<>();

    public AnchorWorld(World world) {
        if (world == null) {
            throw new IllegalArgumentException("AnchorWorld cannot be null");
        }
        this.world = world;
        this.startingLocation = new Location(world, START_X, START_Y, START_Z);
    }

    // ------------------------------------------------------------------
    // Schematic access
    // ------------------------------------------------------------------

    private static synchronized Clipboard getClipboard() {
        if (cachedClipboard != null) return cachedClipboard;

        File file = new File(SCHEMATIC_PATH);
        if (!file.exists()) {
            throw new IllegalStateException("Missing schematic: " + file.getAbsolutePath());
        }
        ClipboardFormat format = ClipboardFormats.findByPath(file.toPath());
        if (format == null) {
            throw new IllegalStateException("Could not determine schematic format: " + file);
        }
        try (FileInputStream input = new FileInputStream(file);
             var reader = format.getReader(input)) {
            cachedClipboard = reader.read();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read schematic " + file, e);
        }
        return cachedClipboard;
    }

    /** Call if the schematic file is replaced at runtime. */
    public static synchronized void reloadSchematic() {
        cachedClipboard = null;
    }

    public static int boxWidth()  { return getClipboard().getRegion().getWidth(); }
    public static int boxHeight() { return getClipboard().getRegion().getHeight(); }
    public static int boxDepth()  { return getClipboard().getRegion().getLength(); }

    // ------------------------------------------------------------------
    // World loading
    // ------------------------------------------------------------------

    /**
     * Loads the single static world at anchor/world. The download runs asynchronously;
     * WorldCreator and all Bukkit world/entity operations run on the server thread.
     */
    public static CompletableFuture<AnchorWorld> load() {
        Bingo4 plugin = Bingo4.getInstance();
        NamespacedKey worldKey = new NamespacedKey(plugin, WORLD_NAME + UUID.randomUUID());
        World loadedWorld = Bukkit.getWorld(worldKey);

        if (loadedWorld != null) {
            AnchorWorld previous = plugin.getAnchorWorld();
            if (previous != null) {
                previous.removeAnchorBoxes();
            }
            removeSavedAnchorFrames(plugin, loadedWorld,
                    plugin.getConfig().getInt("anchor-world.box-count", 0));

            AnchorWorld anchorWorld = new AnchorWorld(loadedWorld);
            plugin.setAnchorWorld(anchorWorld);
            return CompletableFuture.completedFuture(anchorWorld);
        }

        CompletableFuture<AnchorWorld> result = new CompletableFuture<>();
        new WorldDownloader().downloadWorld("world", worldKey.getKey(), "anchor")
                .whenComplete((success, error) -> Bukkit.getScheduler().runTask(plugin, () -> {
                    if (error != null) {
                        result.completeExceptionally(error);
                        return;
                    }
                    if (!Boolean.TRUE.equals(success)) {
                        result.completeExceptionally(new IllegalStateException(
                                "Failed to download AscensionWorlds/anchor/world"));
                        return;
                    }

                    try {
                        WorldCreator creator = new WorldCreator(worldKey);
                        creator.environment(World.Environment.NORMAL);
                        // Do not force a generator/type: retain the blank world's saved settings.
                        World world = creator.createWorld();
                        if (world == null) {
                            throw new IllegalStateException("Paper could not load the AnchorWorld");
                        }

                        removeSavedAnchorFrames(plugin, world,
                                plugin.getConfig().getInt("anchor-world.box-count", 0));
                        AnchorWorld anchorWorld = new AnchorWorld(world);
                        plugin.setAnchorWorld(anchorWorld);
                        TextUtil.debugText("AnchorWorld loaded: " + world.getWorldPath());
                        result.complete(anchorWorld);
                    } catch (Exception exception) {
                        result.completeExceptionally(exception);
                    }
                }));
        return result;
    }

    // ------------------------------------------------------------------
    // Cleanup
    // ------------------------------------------------------------------

    private static void removeSavedAnchorFrames(Bingo4 plugin, World world, int previousBoxCount) {
        // Load only the chunks occupied by the previously built row so their persistent
        // item frames are available for cleanup after a server restart.
        int width = boxWidth();
        int depth = boxDepth();
        int countToLoad = Math.max(0, Math.min(previousBoxCount, 128));
        for (int index = 0; index < countToLoad; index++) {
            int x0 = START_X + index * (width + BOX_GAP);
            int xMax = x0 + width - 1;
            int zMax = START_Z + depth - 1;
            for (int chunkX = Math.floorDiv(x0, 16); chunkX <= Math.floorDiv(xMax, 16); chunkX++) {
                for (int chunkZ = Math.floorDiv(START_Z, 16); chunkZ <= Math.floorDiv(zMax, 16); chunkZ++) {
                    world.getChunkAt(chunkX, chunkZ).load();
                }
            }
        }

        NamespacedKey boxKey = new NamespacedKey(plugin, BOX_ID_KEY);
        NamespacedKey originXKey = new NamespacedKey(plugin, "anchor_box_origin_x");
        NamespacedKey originYKey = new NamespacedKey(plugin, "anchor_box_origin_y");
        NamespacedKey originZKey = new NamespacedKey(plugin, "anchor_box_origin_z");
        Map<String, Location> oldOrigins = new HashMap<>();

        for (ItemFrame frame : world.getEntitiesByClass(ItemFrame.class)) {
            if (!frame.getPersistentDataContainer().has(boxKey, PersistentDataType.STRING)) continue;

            Integer x = frame.getPersistentDataContainer().get(originXKey, PersistentDataType.INTEGER);
            Integer y = frame.getPersistentDataContainer().get(originYKey, PersistentDataType.INTEGER);
            Integer z = frame.getPersistentDataContainer().get(originZKey, PersistentDataType.INTEGER);
            if (x != null && y != null && z != null) {
                oldOrigins.put(x + ":" + y + ":" + z, new Location(world, x, y, z));
            }
            frame.remove();
        }

        for (Location origin : oldOrigins.values()) {
            clearAnchorBoxStructure(world, origin);
        }
    }

    private static void clearAnchorBoxStructure(World world, Location origin) {
        int x0 = origin.getBlockX();
        int y0 = origin.getBlockY();
        int z0 = origin.getBlockZ();
        int width = boxWidth();
        int height = boxHeight();
        int depth = boxDepth();
        for (int x = x0; x < x0 + width; x++) {
            for (int y = y0; y < y0 + height; y++) {
                for (int z = z0; z < z0 + depth; z++) {
                    world.getBlockAt(x, y, z).setType(Material.AIR);
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Box creation
    // ------------------------------------------------------------------

    /**
     * Creates a fresh box for every current team. Call after TeamUtil has created the teams,
     * on the server thread, and after the overworld has been assigned to Bingo4.
     */
    public void createAnchorBoxesForAllTeams() {
        if (!Bukkit.isPrimaryThread()) {
            throw new IllegalStateException("AnchorBoxes must be built on the server thread");
        }

        World mapSourceWorld = plugin.getWorld();
        if (mapSourceWorld == null) {
            throw new IllegalStateException("The overworld must be loaded before AnchorBoxes are built");
        }

        WorldMapRenderer.CacheBounds bounds = WorldMapRenderer.getCacheBounds(mapSourceWorld);
        if (bounds == null || bounds.width() < AnchorBox.WORLD_SIZE
                || bounds.height() < AnchorBox.WORLD_SIZE) {
            throw new IllegalStateException(
                    "Expected a 512x512 scale-0 map-cache for " + mapSourceWorld.getName()
            );
        }

        removeAnchorBoxes();
        List<Team> teams = new ArrayList<>(TeamUtil.getEveryTeam());
        int previousBoxCount = plugin.getConfig().getInt("anchor-world.box-count", 0);
        removeSavedAnchorFrames(plugin, world, Math.max(previousBoxCount, teams.size()));

        teams.sort(Comparator.comparing(Team::getTeamKey));

        int spacing = boxWidth() + BOX_GAP;
        for (int index = 0; index < teams.size(); index++) {
            Team team = teams.get(index);
            Location origin = startingLocation.clone().add(index * spacing, 0, 0);

            try {
                BoxStructure structure = pasteAnchorBoxStructure(origin);
                AnchorBox box = new AnchorBox(team, origin, mapSourceWorld,
                        structure);
                boxOrigins.add(origin.clone());
                teamAnchorBoxMap.put(team, box);
                anchorBoxesById.put(box.getId(), box);
                TextUtil.debugText("Built AnchorBox for " + team.getName() + " at " + origin);
            } catch (Exception exception) {
                clearAnchorBoxStructure(world, origin);
                removeSavedAnchorFrames(plugin, world,
                        plugin.getConfig().getInt("anchor-world.box-count", 0));
                removeAnchorBoxes();
                exception.printStackTrace();
                TextUtil.debugText(String.format("Exception: %s", exception), Level.SEVERE);
                throw new IllegalStateException("Failed to build AnchorBox for " + team.getName(), exception);
            }
        }

        plugin.getConfig().set("anchor-world.box-count", teamAnchorBoxMap.size());
        plugin.saveConfig();
        TextUtil.debugText("Built " + teamAnchorBoxMap.size() + " team AnchorBoxes.");
    }

    /**
     * Pastes the AnchorBox schematic with its minimum corner at {@code origin}, then locates the
     * 4x4 sponge marker grid and the white-carpet spawn point inside it.
     */
    private BoxStructure pasteAnchorBoxStructure(Location origin) throws WorldEditException {
        Clipboard clipboard = getClipboard();
        BlockVector3 min = clipboard.getMinimumPoint();
        BlockVector3 clipboardOrigin = clipboard.getOrigin();

        int x0 = origin.getBlockX();
        int y0 = origin.getBlockY();
        int z0 = origin.getBlockZ();

        // Paste targets the clipboard's origin point; shift it so the region's min corner
        // lands exactly on `origin`.
        BlockVector3 pasteTarget = BlockVector3.at(
                x0 + (clipboardOrigin.x() - min.x()),
                y0 + (clipboardOrigin.y() - min.y()),
                z0 + (clipboardOrigin.z() - min.z())
        );

        try (EditSession editSession = WorldEdit.getInstance()
                .newEditSession(BukkitAdapter.adapt(world))) {
            Operation operation = new ClipboardHolder(clipboard)
                    .createPaste(editSession)
                    .to(pasteTarget)
                    // Paste air too so any leftovers in the blank world are overwritten.
                    .ignoreAirBlocks(false)
                    .build();
            Operations.complete(operation);
        }

        // Locate markers by scanning the clipboard; world position = origin + (pos - min).
        List<BlockVector3> spongePositions = new ArrayList<>();
        List<BlockVector3> copperChestPositions = new ArrayList<>();
        BlockVector3 carpetPosition = null;
        int carpetCount = 0;

        for (BlockVector3 pos : clipboard.getRegion()) {
            Material type = BukkitAdapter.adapt(clipboard.getBlock(pos).getBlockType());
            if (type == Material.SPONGE) {
                spongePositions.add(pos);
            } else if (type == Material.WHITE_CARPET) {
                carpetPosition = pos;
                carpetCount++;
            } else if (type == Material.LAPIS_ORE) {
                int x = x0 + (pos.x() - min.x());
                int y = y0 + (pos.y() - min.y());
                int z = z0 + (pos.z() - min.z());
                createTextDisplay(world.getBlockAt(x, y, z));
            } else if (type == Material.COPPER_CHEST) {
                copperChestPositions.add(pos);
            }
        }

        int expectedMarkers = AnchorBox.GRID_SIZE * AnchorBox.GRID_SIZE;
        if (spongePositions.size() != expectedMarkers) {
            throw new IllegalStateException("Schematic " + SCHEMATIC_NAME + " must contain exactly "
                    + expectedMarkers + " sponge blocks, found " + spongePositions.size());
        }
        if (carpetCount != 1) {
            throw new IllegalStateException("Schematic " + SCHEMATIC_NAME
                    + " must contain exactly one white carpet (spawn marker), found " + carpetCount);
        }

        // Same ordering as before: row by row (Z), then column (X).
        spongePositions.sort(Comparator.comparingInt(BlockVector3::z).thenComparingInt(BlockVector3::x));

        List<Block> mapMarkers = new ArrayList<>(expectedMarkers);
        for (BlockVector3 pos : spongePositions) {
            mapMarkers.add(world.getBlockAt(
                    x0 + (pos.x() - min.x()),
                    y0 + (pos.y() - min.y()),
                    z0 + (pos.z() - min.z())
            ));
        }

        List<Block> chestBlocks = new ArrayList<>();
        for (BlockVector3 pos : copperChestPositions) {
            chestBlocks.add(world.getBlockAt(
                    x0 + (pos.x() - min.x()),
                    y0 + (pos.y() - min.y()),
                    z0 + (pos.z() - min.z())
            ));
        }

        // Remove the carpet marker and stand the player where it was.
        int carpetX = x0 + (carpetPosition.x() - min.x());
        int carpetY = y0 + (carpetPosition.y() - min.y());
        int carpetZ = z0 + (carpetPosition.z() - min.z());
        world.getBlockAt(carpetX, carpetY, carpetZ).setType(Material.AIR);

        Location entrance = new Location(world, carpetX + 0.5, carpetY, carpetZ + 0.5, 180.0f, 0.0f);
        return new BoxStructure(entrance, mapMarkers, chestBlocks);
    }

    private TextDisplay createTextDisplay(Block loc) {
        TextDisplay textDisplay = DisplayUtil.makeTextDisplay(loc.getLocation(),
                List.of(TextUtil.makeText("Right-Click on the Map to teleport to the nearest Void Box", TextUtil.GOLD)),
                0, 0, 400);
        textDisplay.setBillboard(Display.Billboard.CENTER);
        textDisplay.setBackgroundColor(Color.fromARGB(0, 0, 0, 0));
        loc.setType(Material.AIR);
        return textDisplay;
    }

    // ------------------------------------------------------------------
    // Accessors (unchanged)
    // ------------------------------------------------------------------

    public AnchorBox getAnchorBox(ItemFrame frame) {
        String id = frame.getPersistentDataContainer().get(
                new NamespacedKey(plugin, BOX_ID_KEY), PersistentDataType.STRING);
        if (id == null) return null;
        try {
            return anchorBoxesById.get(UUID.fromString(id));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public AnchorBox getAnchorBox(Team team) {
        return teamAnchorBoxMap.get(team);
    }

    /** Finds the player's active box and returns them to their pre-entry location. */
    public boolean exit(PlayerData playerData) {
        if (playerData == null || playerData.getPlayer() == null
                || playerData.getPlayer().getWorld() != world) return false;

        UUID playerId = playerData.getPlayer().getUniqueId();
        for (AnchorBox anchorBox : teamAnchorBoxMap.values()) {
            if (anchorBox.hasReturnLocation(playerId)) {
                return anchorBox.exit(playerData);
            }
        }

        // If the server restarted while someone was inside, their in-memory return point
        // is gone. Still provide a reliable way out of the static world.
        World overworld = plugin.getWorld();
        if (overworld == null) return false;
        Location fallback = overworld.getSpawnLocation().clone().add(0.5, 1.0, 0.5);
        return playerData.getPlayer().teleport(fallback);
    }

    public List<AnchorBox> getAnchorBoxes() {
        return List.copyOf(teamAnchorBoxMap.values());
    }

    public void removeAnchorBoxes() {
        for (AnchorBox anchorBox : new ArrayList<>(teamAnchorBoxMap.values())) {
            anchorBox.removeFrames();
        }
        for (Location origin : new ArrayList<>(boxOrigins)) {
            clearAnchorBoxStructure(world, origin);
        }
        boxOrigins.clear();
        teamAnchorBoxMap.clear();
        anchorBoxesById.clear();
    }

    public World getWorld() {
        return world;
    }

    public Location getStartingLocation() {
        return startingLocation.clone();
    }

    public record BoxStructure(Location entrance, List<Block> mapMarkers, List<Block> chestBlocks) { }
}