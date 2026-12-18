package org.bingo4.Effects;

import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TargetFinder;
import org.bingo4.listeners.VisualBlockListener;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.bingo4.Interfaces.AttackType.ABILITY;
import static org.bingo4.Items.ItemList.GROUND_POUND;
import static org.bukkit.Sound.BLOCK_ROOTED_DIRT_PLACE;

/**
 * Rips up the ground in a length x width box in front of the caster, row by row, and drops it back down.
 * Entities in the box are launched up and back as the wave reaches them.
 * The terrain itself is never modified; the falling blocks are only a visual.
 */
public class GroundPoundEffects {
    // Knockback tuning
    private static final double KNOCK_UP_BLOCKS = 3.0;      // roughly how high targets are launched (2 - 4)
    private static final double KNOCK_BACK_STRENGTH = 0.6;  // horizontal speed, ~melee knockback
    private static final double KNOCK_REACH_HEIGHT = 3.0;   // how far above the caster's feet targets are hit
    private static final double KNOCK_REACH_BELOW = 1.5;    // how far below the caster's feet targets are hit

    // Visual tuning
    private static final double LAND_THRESHOLD = 0.35;      // remove the block this far above the floor (before it can land)
    private static final int GROUND_SEARCH_DEPTH = 6;       // how far down to look for the floor

    private record Piece(FallingBlock block, BlockData data, double landY) {}

    private final Player player;
    private final World world;
    private final double length;
    private final double width;
    private final double spawnHeight;
    private final int rowDelayTicks;

    private final Location origin;
    private final Vector forward;
    private final Vector right;
    private final Vector knockVelocity;
    private final List<List<int[]>> rows = new ArrayList<>();
    private final List<Piece> active = new ArrayList<>();
    private final Set<UUID> knocked = new HashSet<>();

    /**
     * @param length        how far in front of the player the area reaches (X)
     * @param width         total width of the area (Y)
     * @param spawnHeight   how high above the floor the blocks appear before falling (Z, 0.5 - 1.0)
     * @param rowDelayTicks ticks between each row of blocks (U, 2 - 5)
     */
    public GroundPoundEffects(PlayerData caster, double length, double width, double spawnHeight, int rowDelayTicks) {
        player = caster.getPlayer();
        world = player.getWorld();
        this.length = length;
        this.width = width;
        this.spawnHeight = spawnHeight;
        this.rowDelayTicks = Math.max(1, rowDelayTicks);

        // Snapshot the aim so the animation doesn't follow the player around
        origin = player.getLocation().clone();
        forward = TargetFinder.horizontalForward(origin);
        right = forward.clone().crossProduct(new Vector(0, 1, 0));
        knockVelocity = forward.clone().multiply(KNOCK_BACK_STRENGTH).setY(velocityForHeight(KNOCK_UP_BLOCKS));

        buildRows();
        start();
    }

    private void start() {
        world.playSound(origin, Sound.ENTITY_IRON_GOLEM_ATTACK, 1.5f, 0.6f);
        loop();
    }

    private void loop() {
        new BukkitRunnable() {
            int tick = 0;
            int nextRow = 0;
            final int timeout = rows.size() * rowDelayTicks + 100;

            public void run() {
                if (nextRow < rows.size() && tick % rowDelayTicks == 0) {
                    rip(nextRow);
                    nextRow++;
                }

                boolean timedOut = tick > timeout;
                Iterator<Piece> it = active.iterator();
                while (it.hasNext()) {
                    Piece piece = it.next();
                    FallingBlock fb = piece.block();
                    if (timedOut || !fb.isValid() || fb.getLocation().getY() <= piece.landY() + LAND_THRESHOLD) {
                        land(piece);
                        it.remove();
                    }
                }

                if (nextRow >= rows.size() && active.isEmpty()) {
                    stop();
                    cancel();
                    return;
                }
                tick++;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    private void stop() {

    }

    /** Splits the footprint into rows (1 block deep each) of unique block columns, nearest row first. */
    private void buildRows() {
        double half = width / 2.0;
        int rowCount = (int) Math.ceil(length);
        Set<Long> seen = new HashSet<>();
        seen.add(cellKey(origin.getBlockX(), origin.getBlockZ())); // never rip up the block the caster stands on

        for (int row = 0; row < rowCount; row++) {
            List<int[]> cells = new ArrayList<>();
            // Sample every half block so every block column in the (rotated) box gets picked up
            for (double f = row + 0.25; f < row + 1 && f <= length; f += 0.5) {
                for (double r = -half + 0.25; r <= half; r += 0.5) {
                    Vector p = origin.toVector()
                            .add(forward.clone().multiply(f))
                            .add(right.clone().multiply(r));
                    int bx = (int) Math.floor(p.getX());
                    int bz = (int) Math.floor(p.getZ());
                    if (seen.add(cellKey(bx, bz))) cells.add(new int[]{bx, bz});
                }
            }
            rows.add(cells);
        }
    }

    /** Spawns one row of falling ground and knocks back everything the wave reaches. */
    private void rip(int row) {
        for (int[] cell : rows.get(row)) {
            Block ground = findGround(cell[0], cell[1]);
            if (ground == null) continue;

            // Full blocks look like themselves, odd shapes (slabs, paths, etc.) fall back to dirt
            BlockData data = ground.getType().isOccluding() ? ground.getBlockData() : Material.DIRT.createBlockData();
            double surfaceY = ground.getBoundingBox().getMaxY();

            Location spawn = new Location(world, cell[0] + 0.5, surfaceY + spawnHeight, cell[1] + 0.5);
            world.playSound(spawn, BLOCK_ROOTED_DIRT_PLACE, 1f, 0.7f);
            FallingBlock fb = world.spawnFallingBlock(spawn, data);
            fb.setDropItem(false);
            fb.setHurtEntities(false);
            fb.addScoreboardTag(VisualBlockListener.TAG);
            active.add(new Piece(fb, data, surfaceY));
        }

        double rowLength = Math.min(1.0, length - row);
        Location rowStart = origin.clone().add(forward.clone().multiply(row));
        Location rowMid = rowStart.clone().add(forward.clone().multiply(rowLength / 2.0));
        world.playSound(rowMid, Sound.BLOCK_GRAVEL_BREAK, 1.0f, 0.6f);

        for (LivingEntity target : TargetFinder.getInBox(rowStart, rowLength, width,
                KNOCK_REACH_HEIGHT, KNOCK_REACH_BELOW, this::canKnock)) {
            if (knocked.add(target.getUniqueId())) {
                target.setVelocity(knockVelocity.clone());
                ABILITY.createAbilityDamageEvent(player, target, GROUND_POUND.damageHandler());
            }
        }
    }

    private void land(Piece piece) {
        FallingBlock fb = piece.block();
        if (fb.isValid()) {
            Location at = fb.getLocation();
            world.spawnParticle(Particle.BLOCK, at.getX(), piece.landY() + 0.1, at.getZ(),
                    6, 0.3, 0.1, 0.3, 0.05, piece.data());
            fb.remove();
        }
    }

    private boolean canKnock(LivingEntity entity) {
        if (entity instanceof Player p) {
            PlayerData playerData = PlayerUtil.getPlayerData(p);
            if (playerData != null && playerData.getPlayerTeam().getTeam().getOtherTeamMembers(p).contains(player)) {
                return true;
            }
        }

        return !entity.equals(player) && !entity.isDead()
                && !(entity instanceof Player p && p.getGameMode() == GameMode.SPECTATOR);
    }

    /** Nearest solid block under (x, z), searched from just above the caster's feet downwards. */
    private Block findGround(int bx, int bz) {
        if (!world.isChunkLoaded(bx >> 4, bz >> 4)) return null;
        int startY = origin.getBlockY() + 1;
        for (int i = 0; i <= GROUND_SEARCH_DEPTH; i++) {
            Block b = world.getBlockAt(bx, startY - i, bz);
            if (!b.isPassable() && !b.isLiquid()) return b;
        }
        return null;
    }

    private static long cellKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    /** Simulates vanilla entity gravity to find the upward velocity that peaks at the given height. */
    private static double velocityForHeight(double blocks) {
        for (double v = 0.1; v < 3.0; v += 0.01) {
            double y = 0;
            double vy = v;
            while (vy > 0) {
                y += vy;
                vy = (vy - 0.08) * 0.98;
            }
            if (y >= blocks) return v;
        }
        return 3.0;
    }
}