package org.bingo4.Structures.AnchorPoints;

import net.minecraft.world.entity.Entity;
import org.bingo4.Bingo4;
import org.bingo4.MainMenuUI.Map.AnchorMapRenderer;
import org.bingo4.MainMenuUI.Map.WorldMapRenderer;
import org.bingo4.Mobs.MapArrow;
import org.bingo4.Player.Cooldowns.CombatTimer;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Teams.Team;
import org.bingo4.Utility.TextUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapView;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.logging.Level;

/**
 * Team-owned map interface inside AnchorWorld. AnchorWorld constructs the room and supplies
 * its entrance and 4x4 sponge marker blocks; this class owns maps, frames, and click handling.
 */
public final class AnchorBox {

    public static final int GRID_SIZE = 4;
    public static final int MAP_PIXELS = 256;
    public static final int WORLD_SIZE = GRID_SIZE * MAP_PIXELS;

    private static final String BOX_ID_KEY = AnchorWorld.BOX_ID_KEY;
    private static final String TILE_X_KEY = "anchor_map_tile_x";
    private static final String TILE_Z_KEY = "anchor_map_tile_z";
    private static final String ORIGIN_X_KEY = "anchor_box_origin_x";
    private static final String ORIGIN_Y_KEY = "anchor_box_origin_y";
    private static final String ORIGIN_Z_KEY = "anchor_box_origin_z";

    private final Bingo4 plugin = Bingo4.getInstance();
    private final UUID id = UUID.randomUUID();
    private final Team team;
    private final Location boxOrigin;
    private final Location entrance;
    private final int mapMinX;
    private final int mapMinZ;
    private final MapView[][] mapViews = new MapView[GRID_SIZE][GRID_SIZE];
    private final Map<UUID, Tile> frames = new HashMap<>();
    private final Map<UUID, Location> returnLocations = new HashMap<>();

    // Floor-marker grid info, used to convert overworld coordinates into box-floor coordinates.
    private final org.bukkit.World markerWorld;
    private final int markerMinX;
    private final int markerMinZ;
    private final int markerY;
    private final Map<UUID, List<MapArrow>> arrows = new HashMap<>();

    public AnchorBox(
            @NotNull Team team,
            @NotNull Location boxOrigin,
            @NotNull org.bukkit.World mapSourceWorld,
            @NotNull AnchorWorld.BoxStructure structure
            ) {
        this.team = Objects.requireNonNull(team, "team");
        this.boxOrigin = Objects.requireNonNull(boxOrigin, "boxOrigin").clone();
        this.entrance = Objects.requireNonNull(structure.entrance(), "entrance").clone();
        Objects.requireNonNull(mapSourceWorld, "mapSourceWorld");
        Objects.requireNonNull(structure.mapMarkers(), "mapMarkers");

        if (this.entrance.getWorld() == null) {
            throw new IllegalArgumentException("AnchorBox entrance must have a world");
        }

        WorldMapRenderer.CacheBounds bounds = WorldMapRenderer.getCacheBounds(mapSourceWorld);
        if (bounds == null || bounds.width() < WORLD_SIZE || bounds.height() < WORLD_SIZE) {
            throw new IllegalStateException(
                    "AnchorBox requires a "+ WORLD_SIZE +"x^2 scale-0 map-cache for " + mapSourceWorld.getName()
            );
        }
        this.mapMinX = bounds.minX();
        this.mapMinZ = bounds.minZ();

        validateMapMarkers(structure.mapMarkers());

        Block firstMarker = structure.mapMarkers().getFirst();
        this.markerWorld = firstMarker.getWorld();
        this.markerY = firstMarker.getY();
        this.markerMinX = structure.mapMarkers().stream().mapToInt(Block::getX).min().orElseThrow();
        this.markerMinZ = structure.mapMarkers().stream().mapToInt(Block::getZ).min().orElseThrow();

        initializeMapViews(mapSourceWorld);
        initializeFrames(structure.mapMarkers());
        initializeCopperChest(structure.chestBlocks());
    }

    private void initializeCopperChest(List<Block> chestBlocks) {
        for (Block block : chestBlocks) {
            new AnchorWorldChestGUI(team, block);
        }
    }

    private void initializeMapViews(org.bukkit.World mapSourceWorld) {
        for (int tileZ = 0; tileZ < GRID_SIZE; tileZ++) {
            for (int tileX = 0; tileX < GRID_SIZE; tileX++) {
                MapView mapView = Bukkit.createMap(entrance.getWorld());
                mapView.setScale(MapView.Scale.CLOSE);
                mapView.setTrackingPosition(false);
                mapView.setUnlimitedTracking(false);
                mapView.setLocked(true);

                int tileOriginX = mapMinX + tileX * MAP_PIXELS;
                int tileOriginZ = mapMinZ + tileZ * MAP_PIXELS;
                mapView.setCenterX(tileOriginX + MAP_PIXELS / 2);
                mapView.setCenterZ(tileOriginZ + MAP_PIXELS / 2);

                // Terrain is read from the overworld cache; the MapView itself belongs to AnchorWorld.
                if (!WorldMapRenderer.install(mapView, mapSourceWorld)) {
                    throw new IllegalStateException(
                            "Could not install the overworld map cache for " + mapSourceWorld.getName()
                    );
                }
                mapView.addRenderer(new AnchorMapRenderer(team));
                mapViews[tileX][tileZ] = mapView;
            }
        }
    }

    private void validateMapMarkers(List<Block> mapMarkers) {
        if (mapMarkers.size() != GRID_SIZE * GRID_SIZE) {
            throw new IllegalArgumentException(
                    "AnchorBox requires exactly 16 sponge markers; received " + mapMarkers.size()
            );
        }

        Block first = mapMarkers.getFirst();
        int minX = first.getX();
        int maxX = first.getX();
        int minZ = first.getZ();
        int maxZ = first.getZ();
        int y = first.getY();
        org.bukkit.World markerWorld = first.getWorld();
        Set<String> coordinates = new HashSet<>();

        for (Block marker : mapMarkers) {
            if (marker.getWorld() != markerWorld || marker.getY() != y) {
                throw new IllegalArgumentException("All map markers must share one world and Y level");
            }
            if (marker.getType() != Material.SPONGE) {
                throw new IllegalArgumentException("Expected sponge map marker at " + marker.getLocation());
            }
            if (!coordinates.add(marker.getX() + ":" + marker.getZ())) {
                throw new IllegalArgumentException("Duplicate map marker at " + marker.getLocation());
            }
            minX = Math.min(minX, marker.getX());
            maxX = Math.max(maxX, marker.getX());
            minZ = Math.min(minZ, marker.getZ());
            maxZ = Math.max(maxZ, marker.getZ());
        }

        if (maxX - minX != GRID_SIZE - 1 || maxZ - minZ != GRID_SIZE - 1
                || coordinates.size() != GRID_SIZE * GRID_SIZE) {
            throw new IllegalArgumentException("Map sponge markers must form a contiguous 4x4 grid");
        }
    }

    private void initializeFrames(List<Block> mapMarkers) {
        List<Block> ordered = new ArrayList<>(mapMarkers);
        ordered.sort(Comparator.comparingInt(Block::getZ).thenComparingInt(Block::getX));
        int minX = ordered.stream().mapToInt(Block::getX).min().orElseThrow();
        int minZ = ordered.stream().mapToInt(Block::getZ).min().orElseThrow();

        for (Block marker : ordered) {
            int tileX = marker.getX() - minX;
            int tileZ = marker.getZ() - minZ;

            Location frameLocation = marker.getLocation().add(0.5, 1.5, 0.5);
            ItemFrame frame = (ItemFrame) marker.getWorld().spawnEntity(frameLocation, EntityType.ITEM_FRAME);
            frame.setFacingDirection(BlockFace.UP, true);
            frame.setInvulnerable(true);
            frame.setFixed(true);
            frame.setItemDropChance(0.0f);
            frame.setPersistent(true);
            frame.setSilent(true);

            frame.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, BOX_ID_KEY), PersistentDataType.STRING, id.toString());
            frame.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, TILE_X_KEY), PersistentDataType.INTEGER, tileX);
            frame.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, TILE_Z_KEY), PersistentDataType.INTEGER, tileZ);
            frame.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, ORIGIN_X_KEY), PersistentDataType.INTEGER, boxOrigin.getBlockX());
            frame.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, ORIGIN_Y_KEY), PersistentDataType.INTEGER, boxOrigin.getBlockY());
            frame.getPersistentDataContainer().set(
                    new NamespacedKey(plugin, ORIGIN_Z_KEY), PersistentDataType.INTEGER, boxOrigin.getBlockZ());

            ItemStack mapItem = new ItemStack(Material.FILLED_MAP);
            MapMeta mapMeta = (MapMeta) mapItem.getItemMeta();
            mapMeta.setMapView(mapViews[tileX][tileZ]);
            mapItem.setItemMeta(mapMeta);
            frame.setItem(mapItem);

            frames.put(frame.getUniqueId(), new Tile(tileX, tileZ));
        }
    }

    public boolean enter(PlayerData playerData) {
        return enter(playerData, true, false);
    }

    /**
     * Teleports a living team member from the overworld into their team's AnchorBox.
     */
    public boolean enter(PlayerData playerData, boolean playSound, boolean forceEntry) {
        if (playerData == null || playerData.getPlayer() == null) return false;
        Player player = playerData.getPlayer();

        if ((!player.isOnline() || !playerData.checkState(PlayerData.STATE_ALIVE)) && !forceEntry) return false;
        if (playerData.getPlayerTeam() == null || playerData.getPlayerTeam().getTeam() != team) return false;
//        if (!plugin.getGameState().canTeleport(player)) return false;
        if (CombatTimer.getInstance().isOnCooldown(player) && !forceEntry) return false;

        Location previousLocation = player.getLocation().clone();
        if (!player.teleport(entrance.clone())) return false;
        player.setRotation(-135, 0);

        returnLocations.put(player.getUniqueId(), previousLocation);
        showAnchorArrows(playerData);
        if (playSound) {
            player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRAVEL, 0.8f, 1.1f);
        }
        return true;
    }

    /** Returns a player to the location from which they entered the AnchorBox. */
    public boolean exit(PlayerData playerData) {
        if (playerData == null || playerData.getPlayer() == null) return false;
        Player player = playerData.getPlayer();
        if (!player.isOnline() || player.getWorld() != entrance.getWorld()) return false;

        Location destination = returnLocations.get(player.getUniqueId());
        if (destination == null || destination.getWorld() == null) {
            // A server restart can discard the in-memory return location. Keep the exit usable.
            org.bukkit.World overworld = plugin.getWorld();
            if (overworld == null) return false;
            destination = overworld.getSpawnLocation().clone().add(0.5, 1.0, 0.5);
        }

        if (!player.teleport(destination)) return false;
        player.setRotation(-135, 0);
        returnLocations.remove(player.getUniqueId());
        player.playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.8f, 1.1f);
        return true;
    }

    /**
     * Handles a right-click on one of this box's floor map frames. Paper supplies the precise
     * hit position relative to the frame entity; the frame faces UP, so its X/Z axes align with
     * the physical map's east/west and north/south axes.
     */
    public boolean handleMapClick(PlayerInteractAtEntityEvent event, PlayerData playerData) {
        if (!(event.getRightClicked() instanceof ItemFrame frame)) return false;
        Tile tile = frames.get(frame.getUniqueId());
        if (tile == null) return false;

        event.setCancelled(true);
        Player player = event.getPlayer();

        if (playerData == null || playerData.getPlayerTeam() == null
                || playerData.getPlayerTeam().getTeam() != team) {
            player.sendMessage("That AnchorBox does not belong to your team.");
            return true;
        }
        if (!playerData.checkState(PlayerData.STATE_ALIVE)) return true;
//        if (!plugin.getGameState().canTeleport(player)
//                || CombatTimer.getInstance().isOnCooldown(player)) {
//            return true;
//        }

        Vector hit = event.getClickedPosition();
        if (hit == null) {
            player.sendMessage("Could not determine where you clicked on the map.");
            return true;
        }

        double localX = clamp(hit.getX() + 0.5, 0.0, 1.0);
        double localZ = clamp(hit.getZ() + 0.5, 0.0, 1.0);

        int tileOriginX = mapMinX + tile.x() * MAP_PIXELS;
        int tileOriginZ = mapMinZ + tile.z() * MAP_PIXELS;
        double targetX = tileOriginX + Math.min(MAP_PIXELS - 0.001, localX * MAP_PIXELS);
        double targetZ = tileOriginZ + Math.min(MAP_PIXELS - 0.001, localZ * MAP_PIXELS);

        AnchorPoint nearest = getNearestOpenAnchorPoint(targetX, targetZ);
        if (nearest == null) {
            TextUtil.errorMessage(player, "Your team has no open AnchorPoints to travel to there.");
            return true;
        }

        if (!nearest.teleport(playerData)) {
            TextUtil.errorMessage(player, "You cannot teleport right now.");
        }
        return true;
    }

    /** Finds the nearest open AnchorPoint using X/Z distance only; elevation is ignored. */
    public AnchorPoint getNearestOpenAnchorPoint(double targetX, double targetZ) {
        return team.getTeamAnchors().getAnchorPoints().stream()
                .filter(anchor -> {
                    Location location = anchor.getLocation();
                    double dx = location.getX() - targetX;
                    double dz = location.getZ() - targetZ;
                    return dx * dx + dz * dz <= 750.0;
                })
                .min(Comparator.comparingDouble(anchor -> {
                    Location location = anchor.getLocation();
                    double dx = location.getX() - targetX;
                    double dz = location.getZ() - targetZ;
                    return dx * dx + dz * dz;
                }))
                .orElse(null);
    }

    /** Converts an overworld X/Z into the matching spot on the AnchorBox floor map. */
    private Location toBoxLocation(Location anchorLocation) {
        double mapX = (anchorLocation.getX() - mapMinX) / MAP_PIXELS; // 0..GRID_SIZE in tile units
        double mapZ = (anchorLocation.getZ() - mapMinZ) / MAP_PIXELS;
        if (mapX < 0 || mapX >= GRID_SIZE || mapZ < 0 || mapZ >= GRID_SIZE) return null;

        // Frames sit on top of the sponge markers (block Y + 1); lift slightly to avoid z-fighting.
        return new Location(markerWorld, markerMinX + mapX, markerY + 1.1, markerMinZ + mapZ);
    }

    /** Spawns an arrow on every one of the team's anchors, visible only to this player. */
    public void showAnchorArrows(PlayerData playerData) {
        Player player = playerData.getPlayer();
        if (player == null) return;
        clearAnchorArrows(player.getUniqueId());

        List<MapArrow> created = new ArrayList<>();
        for (AnchorPoint anchor : team.getTeamAnchors().getAnchorPoints()) {
            Location boxLocation = toBoxLocation(anchor.getLocation());
            if (boxLocation == null) continue; // anchor outside the mapped area

            // TODO: anchor.getName() is a guess; use whatever label AnchorPoint actually has.
            created.add(new MapArrow(boxLocation, playerData, TextUtil.makeText(anchor.getName())));
        }
        arrows.put(player.getUniqueId(), created);
    }

    /**
     * Updates the anchor arrows for players currently inside the voidbox. This method is only used in case a player
     * updates an anchor point when a player is still inside.
     */
    public void updateAnchorArrows() {
        for (Player player : boxOrigin.getWorld().getPlayers()) {
            PlayerData playerData = PlayerUtil.getPlayerData(player);
            if (playerData == null) continue;
            if (team.getTeamMembersData().contains(playerData)) {
                showAnchorArrows(playerData);
            }
        }
    }

    public void clearAnchorArrows(UUID playerId) {
        List<MapArrow> list = arrows.remove(playerId);
        if (list == null) return;
        clearAnchorArrows(list, 5);
    }

    private void clearAnchorArrows(List<MapArrow> arrows, int tries) {
        if (tries <= 0) return;
        new BukkitRunnable() {
            @Override
            public void run() {
                List<MapArrow> unclearedArrows = new ArrayList<>();
                for (MapArrow arrow : arrows) {
                    org.bukkit.entity.Entity e = plugin.getAnchorWorld().getWorld().getEntity(arrow.getUUID());
                    if (e == null) {
                        TextUtil.debugText("Arrow Map entity didn't clear ", Level.INFO);
                        unclearedArrows.add(arrow);
                    } else {
                        e.remove();
                    }
                }
                clearAnchorArrows(unclearedArrows, tries - 1);
            }
        }.runTaskLater(plugin, tries > 1 ? 5 : 20);

    }

    public void removeFrames() {
        for (UUID frameId : new ArrayList<>(frames.keySet())) {
            org.bukkit.entity.Entity entity = Bukkit.getEntity(frameId);
            if (entity != null) entity.remove();
        }
        frames.clear();
        returnLocations.clear();

        for (List<MapArrow> list : arrows.values()) list.forEach(mapArrow -> mapArrow.remove(Entity.RemovalReason.DISCARDED));
        arrows.clear();
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public boolean hasReturnLocation(UUID playerId) {
        return returnLocations.containsKey(playerId);
    }

    public UUID getId() {
        return id;
    }

    public Team getTeam() {
        return team;
    }

    public Location getEntrance() {
        return entrance.clone();
    }

    public MapView getMapView(int tileX, int tileZ) {
        if (tileX < 0 || tileX >= GRID_SIZE || tileZ < 0 || tileZ >= GRID_SIZE) {
            throw new IndexOutOfBoundsException("Map tile outside 4x4 grid: " + tileX + "," + tileZ);
        }
        return mapViews[tileX][tileZ];
    }

    private record Tile(int x, int z) { }
}