package org.bingo4.Effects;

import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/**
 * One launch towards the hook. The player keeps the momentum and flies in an arc, with no steady pull.
 * A hook near their feet launches them straight up.
 */
public class GrappleLauncherEffects {
    // Launch tuning
    private static final double LAUNCH_STRENGTH = 0.105;  // sideways speed per block of distance
    private static final double GROUND_BOOST = 1.4;       // ground friction eats speed on the first tick
    private static final double MAX_SIDEWAYS = 3.0;
    private static final double ARC_HEIGHT = 2.5;         // how far above the hook the arc aims
    private static final double MAX_UPWARD = 2.2;

    // Hook at your feet
    private static final double FLING_RADIUS = 4.0;
    private static final double FLING_POWER = 1.6;

    private static final int ROPE_TICKS = 12;

    private final PlayerData playerData;
    private final Player player;
    private final Location anchor;
    private final Location from;
    private final BlockDisplay anvil;
    private final BlockDisplay rope;

    public GrappleLauncherEffects(PlayerData playerData, Location anchor, Location playerLocation,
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
        player.setVelocity(launchVelocity());
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.5f, 0.6f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 1.0f, 1.5f);
        loop();
    }

    private Vector launchVelocity() {
        Vector offset = anchor.toVector().subtract(from.toVector());
        double height = offset.getY();
        Vector flat = offset.setY(0);
        double distance = flat.length();

        if (distance <= FLING_RADIUS && height <= 1.0 && height >= -4.0) {
            return new Vector(0, FLING_POWER, 0);
        }

        double sideways = distance * LAUNCH_STRENGTH * (player.isOnGround() ? GROUND_BOOST : 1.0);
        Vector velocity = distance < 0.1
                ? new Vector()
                : flat.normalize().multiply(Math.min(MAX_SIDEWAYS, sideways));

        // Upward speed needed to rise a bit above the hook
        double rise = Math.max(0, height) + ARC_HEIGHT;
        return velocity.setY(Math.min(MAX_UPWARD, 1.1 * Math.sqrt(2 * 0.08 * rise)));
    }

    /** Keeps the rope attached for the start of the flight and stops fall damage until landing. */
    private void loop() {
        new BukkitRunnable() {
            int tick = 0;
            boolean attached = true;

            public void run() {
                boolean valid = player.isOnline() && playerData.checkState(PlayerData.STATE_ALIVE)
                        && player.getWorld().equals(anchor.getWorld());

                if (attached && (!valid || tick >= ROPE_TICKS
                        || player.getLocation().distanceSquared(anchor) < 4)) {
                    detach();
                    attached = false;
                }
                if (!valid || tick > 160 || (tick > 5 && player.isOnGround())) {
                    if (attached) detach();
                    cancel();
                    return;
                }
                if (attached) {
                    GrapplingHookEffects.stretchRope(rope, GrapplingHookEffects.handLocation(player), anchor);
                }
                player.setFallDistance(0);
                tick++;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    private void detach() {
        anvil.remove();
        rope.remove();
        GrapplingHookEffects.setBusy(player, false);
    }
}