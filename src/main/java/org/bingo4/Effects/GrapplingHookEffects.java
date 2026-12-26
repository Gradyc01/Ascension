package org.bingo4.Effects;

import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Moves a player once their hook has landed. A hook near their feet flings them up, anything else reels
 * them in. Also owns the anvil and rope displays, and removes them when done.
 */
public class GrapplingHookEffects {
    // Fling: anchor this close sideways, and no higher / lower than this compared to the feet
    private static final double FLING_RADIUS = 4.0;
    private static final double FLING_MAX_ABOVE = 1.0;
    private static final double FLING_MAX_BELOW = 4.0;
    private static final double FLING_MIN_POWER = 1.2;
    private static final double FLING_BONUS_POWER = 0.6;  // added the closer the hook is

    // Pull
    private static final double MAX_PULL_SPEED = 1.6;
    private static final double ARRIVE_DISTANCE = 1.8;
    private static final int MAX_PULL_TICKS = 50;

    private static final float ROPE_WIDTH = 0.06f;
    private static final float ANVIL_SIZE = 0.6f;
    private static final Set<UUID> BUSY = new HashSet<>();

    private final PlayerData playerData;
    private final Player player;
    private final Location anchor;
    private final Location from;
    private final BlockDisplay anvil;
    private final BlockDisplay rope;

    public GrapplingHookEffects(PlayerData playerData, Location anchor, Location playerLocation,
                                BlockDisplay anvil, BlockDisplay rope) {
        this.playerData = playerData;
        player = playerData.getPlayer();
        this.anchor = anchor.clone();
        from = playerLocation.clone();
        this.anvil = anvil;
        this.rope = rope;
        start();
    }

    private void start() {
        double dx = anchor.getX() - from.getX();
        double dz = anchor.getZ() - from.getZ();
        double sideways = Math.hypot(dx, dz);
        double height = anchor.getY() - from.getY();

        if (sideways <= FLING_RADIUS && height <= FLING_MAX_ABOVE && height >= -FLING_MAX_BELOW) {
            fling(dx, dz, sideways);
        } else {
            pull();
        }
    }

    private void fling(double dx, double dz, double sideways) {
        double power = FLING_MIN_POWER + FLING_BONUS_POWER * (1 - sideways / FLING_RADIUS);
        Vector velocity = sideways < 0.1 ? new Vector() : new Vector(dx, 0, dz).normalize().multiply(0.2);
        player.setVelocity(velocity.setY(power));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 1.5f);

        new BukkitRunnable() {
            int tick = 0;

            public void run() {
                if (tick++ >= 8 || !valid()) {
                    cancel();
                    finish();
                    return;
                }
                stretchRope(rope, handLocation(player), anchor);
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    private void pull() {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.5f, 0.6f);

        new BukkitRunnable() {
            int tick = 0;
            int stuckTicks = 0;
            double closest = Double.MAX_VALUE;

            public void run() {
                if (!valid()) {
                    cancel();
                    finish();
                    return;
                }

                Vector toAnchor = anchor.toVector().subtract(player.getLocation().add(0, 1, 0).toVector());
                double distance = toAnchor.length();
                if (distance < closest - 0.1) {
                    closest = distance;
                    stuckTicks = 0;
                } else {
                    stuckTicks++;
                }

                if (distance <= ARRIVE_DISTANCE || stuckTicks > 8 || tick >= MAX_PULL_TICKS) {
                    // Small hop at the end to help get over ledges
                    if (distance > 0.01) player.setVelocity(toAnchor.normalize().multiply(0.3).setY(0.6));
                    cancel();
                    finish();
                    return;
                }

                double speed = Math.min(MAX_PULL_SPEED, 0.6 + tick * 0.15);
                Vector velocity = toAnchor.normalize().multiply(Math.min(speed, distance));
                velocity.setY(velocity.getY() + 0.1); // counter gravity
                player.setVelocity(velocity);
                player.setFallDistance(0);
                stretchRope(rope, handLocation(player), anchor);
                tick++;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    private boolean valid() {
        return player.isOnline() && playerData.checkState(PlayerData.STATE_ALIVE)
                && player.getWorld().equals(anchor.getWorld());
    }

    private void finish() {
        anvil.remove();
        rope.remove();
        setBusy(player, false);
        preventFallDamage();
    }

    /** No fall damage from this launch. Ends on landing, or after 5 seconds. */
    private void preventFallDamage() {
        new BukkitRunnable() {
            int tick = 0;

            public void run() {
                if (!player.isOnline() || tick++ > 100 || (tick > 5 && player.isOnGround())) {
                    cancel();
                    return;
                }
                player.setFallDistance(0);
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    // ------------------------------------------------------------------
    // Shared with the throw animation
    // ------------------------------------------------------------------

    public static boolean isBusy(Player player) {
        return BUSY.contains(player.getUniqueId());
    }

    public static void setBusy(Player player, boolean busy) {
        if (busy) BUSY.add(player.getUniqueId());
        else BUSY.remove(player.getUniqueId());
    }

    public static Location handLocation(Player player) {
        double yaw = Math.toRadians(player.getLocation().getYaw());
        return player.getEyeLocation().add(-Math.cos(yaw) * 0.35, -0.45, -Math.sin(yaw) * 0.35);
    }

    public static BlockDisplay spawnAnvil(Location at) {
        float half = ANVIL_SIZE / 2;
        return at.getWorld().spawn(flat(at), BlockDisplay.class, display -> {
            display.setBlock(Material.ANVIL.createBlockData());
            display.setTransformation(new Transformation(new Vector3f(-half, -half, -half),
                    new Quaternionf(), new Vector3f(ANVIL_SIZE), new Quaternionf()));
            display.setTeleportDuration(1);
            display.setPersistent(false);
        });
    }

    public static void moveAnvil(BlockDisplay anvil, Location at) {
        anvil.teleport(flat(at));
    }

    /** A thin brown beam, so it looks like a lead at any length. */
    public static BlockDisplay spawnRope(Location at) {
        return at.getWorld().spawn(flat(at), BlockDisplay.class, display -> {
            display.setBlock(Material.BROWN_WOOL.createBlockData());
            display.setTransformation(new Transformation(new Vector3f(), new Quaternionf(),
                    new Vector3f(0), new Quaternionf()));
            display.setTeleportDuration(1);
            display.setPersistent(false);
        });
    }

    public static void stretchRope(BlockDisplay rope, Location start, Location end) {
        Vector3f line = end.toVector().subtract(start.toVector()).toVector3f();
        float length = line.length();
        if (length < 0.01f) return;

        Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(0, 0, 1), line.normalize());
        Vector3f offset = new Vector3f(-ROPE_WIDTH / 2, -ROPE_WIDTH / 2, 0).rotate(rotation);
        rope.teleport(flat(start));
        rope.setInterpolationDelay(0);
        rope.setInterpolationDuration(1);
        rope.setTransformation(new Transformation(offset, rotation,
                new Vector3f(ROPE_WIDTH, ROPE_WIDTH, length), new Quaternionf()));
    }

    // Displays must not inherit yaw / pitch or the rope would point the wrong way
    private static Location flat(Location at) {
        return new Location(at.getWorld(), at.getX(), at.getY(), at.getZ());
    }
}