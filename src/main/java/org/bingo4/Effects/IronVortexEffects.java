package org.bingo4.Effects;

import org.bingo4.Bingo4;
import org.bingo4.Items.Songs.Ability;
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
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.bingo4.Interfaces.AttackType.ABILITY;
import static org.bingo4.Items.ItemList.GROUND_POUND;
import static org.bingo4.Items.ItemList.IRON_VORTEX;

/**
 * Telegraphed pull. For 2 seconds a ring of iron blocks closes in above the caster, then everything
 * inside the radius at that moment is blinded, weakened and sucked towards the caster.
 */
public class IronVortexEffects {
    // Windup visual
    private static final int BLOCK_COUNT = 8;
    private static final double HEIGHT = 3.0;           // how high above the caster's feet the iron blocks float
    private static final double END_RADIUS = 1.2;       // radius the blocks close in to
    private static final int WINDUP_TICKS = 40;         // 2 seconds
    private static final double SPIN_PER_TICK = 0.05;   // radians, a slight swirl while closing in

    // Pull
    private static final int PULL_TICKS = 12;
    private static final double PULL_SPEED = 0.9;       // max blocks/tick
    private static final double STOP_DISTANCE = 1.5;    // targets stop being pulled when this close
    private static final double REACH_HEIGHT = 3.0;     // vertical band of the circle above the caster's feet
    private static final double REACH_BELOW = 2.0;      // and below

    private final Player player;
    private final World world;
    private final double radius;
    private final int seconds;
    private final double visualRadius;
    private final PlayerData caster;

    /**
     * @param radius       radius of the area that pulls people in (X)
     * @param seconds      how long blindness and weakness last (Y)
     * @param visualRadius radius of the circle the iron blocks start on (Z)
     */
    public IronVortexEffects(PlayerData caster, double radius, int seconds, double visualRadius) {
        this.caster = caster;
        player = caster.getPlayer();
        world = player.getWorld();
        this.radius = radius;
        this.seconds = seconds;
        this.visualRadius = visualRadius;
        start();
    }

    private void start() {
        loop();
    }

    private void loop() {
        new BukkitRunnable() {
            int tick = 0;
            final List<FallingBlock> blocks = new ArrayList<>();
            List<LivingEntity> targets = new ArrayList<>();

            public void run() {
                if (!caster.checkState(PlayerData.STATE_ALIVE) || !player.isOnline()) {
                    removeBlocks(blocks);
                    canceled();
                    cancel();
                    return;
                }

                Location center = player.getLocation();

                if (tick < WINDUP_TICKS) {
                    if (tick == 0) spawnBlocks(blocks, center);
                    if (tick % 10 == 0) {
                        float pitch = 0.5f + 0.7f * (tick / (float) WINDUP_TICKS);
                        world.playSound(center, Sound.BLOCK_ANVIL_FALL, 1.5f, pitch);
                    }
                    moveBlocks(blocks, center, tick + 1);
                } else {
                    int pullTick = tick - WINDUP_TICKS;
                    if (pullTick == 0) {
                        removeBlocks(blocks);
                        targets = climax(center);
                    }
                    if (pullTick >= PULL_TICKS) {
                        stop();
                        cancel();
                        return;
                    }
                    pull(targets, center, pullTick);
                }
                tick++;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    private void stop() {

    }

    private void canceled() {

    }

    // ---------------------------------------------------------------------
    // Windup
    // ---------------------------------------------------------------------

    private void spawnBlocks(List<FallingBlock> blocks, Location center) {
        for (int i = 0; i < BLOCK_COUNT; i++) {
            Location loc = blockPosition(center, i, 0);
            FallingBlock fb = world.spawnFallingBlock(loc, Material.IRON_BLOCK.createBlockData());
            fb.setGravity(false);
            fb.setDropItem(false);
            fb.setHurtEntities(false);
            fb.setInvulnerable(true);
            fb.setPersistent(false);
            fb.addScoreboardTag(VisualBlockListener.TAG);
            blocks.add(fb);
        }
    }

    /** Moves every block to where it should be at windup tick {@code t} (follows the caster). */
    private void moveBlocks(List<FallingBlock> blocks, Location center, int t) {
        for (int i = 0; i < blocks.size(); i++) {
            FallingBlock fb = blocks.get(i);
            if (!fb.isValid()) continue;
            Vector step = blockPosition(center, i, t).toVector().subtract(fb.getLocation().toVector());
            if (step.lengthSquared() > 9) step.normalize().multiply(3); // keep velocities sane if the caster moves fast
            fb.setVelocity(step);
        }
    }

    /** Position of block i at windup tick t: spirals inward, accelerating like it is being sucked in. */
    private Location blockPosition(Location center, int i, int t) {
        double progress = Math.min(1.0, t / (double) WINDUP_TICKS);
        double eased = progress * progress;
        double r = visualRadius + (END_RADIUS - visualRadius) * eased;
        double angle = (2 * Math.PI * i / BLOCK_COUNT) + t * SPIN_PER_TICK;
        return new Location(world,
                center.getX() + Math.cos(angle) * r,
                center.getY() + HEIGHT,
                center.getZ() + Math.sin(angle) * r);
    }

    private void removeBlocks(List<FallingBlock> blocks) {
        for (FallingBlock fb : blocks) {
            if (fb.isValid()) fb.remove();
        }
        blocks.clear();
    }

    // ---------------------------------------------------------------------
    // Climax + pull
    // ---------------------------------------------------------------------

    /** Picks everyone currently inside the circle, debuffs them and plays the big sounds. */
    private List<LivingEntity> climax(Location center) {
        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.7f);
        world.playSound(center, Sound.BLOCK_ANVIL_LAND, 2.0f, 0.5f);

        List<LivingEntity> targets = TargetFinder.getInCylinder(center, radius, REACH_HEIGHT, REACH_BELOW,
                e -> {
                    if (e instanceof Player p) {
                        PlayerData playerData = PlayerUtil.getPlayerData(p);
                        if (playerData != null && playerData.getPlayerTeam().getTeam().getOtherTeamMembers(p).contains(player)) {
                            return true;
                        }
                    }

                    return !e.equals(player)
                            && !e.isDead()
                            && !(e instanceof Player p && p.getGameMode() == GameMode.SPECTATOR);
                });

        int ticks = seconds * 20;
        for (LivingEntity target : targets) {
            target.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, ticks, 0, false, true));
            target.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, ticks, 0, false, true));
            ABILITY.createAbilityDamageEvent(player, target, IRON_VORTEX.damageHandler());
        }
        return targets;
    }

    private void pull(List<LivingEntity> targets, Location center, int step) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        // A shell of angry villager particles that collapses onto the caster
        double progress = step / (double) PULL_TICKS;
        double shellRadius = radius * (1.0 - progress);
        int count = (int) Math.min(200, 25 + shellRadius * 10);
        for (int i = 0; i < count; i++) {
            double angle = rng.nextDouble() * 2 * Math.PI;
            double h = rng.nextDouble() * 2.0;
            world.spawnParticle(Particle.ANGRY_VILLAGER,
                    center.getX() + Math.cos(angle) * shellRadius,
                    center.getY() + 0.2 + h,
                    center.getZ() + Math.sin(angle) * shellRadius,
                    1, 0, 0, 0, 0);
        }

        for (LivingEntity target : targets) {
            if (!target.isValid()) continue;

            // Particles on the victims themselves
            Location eye = target.getEyeLocation();
            world.spawnParticle(Particle.ANGRY_VILLAGER, eye.getX(), eye.getY() + 0.3, eye.getZ(),
                    4, 0.3, 0.4, 0.3, 0);

            Vector toward = center.toVector().subtract(target.getLocation().toVector());
            toward.setY(0);
            double dist = toward.length();
            if (dist <= STOP_DISTANCE) continue;

            Vector velocity = toward.normalize().multiply(Math.min(PULL_SPEED, dist * 0.5));
            // Small hop when grounded so friction doesn't eat the pull
            velocity.setY(target.isOnGround() ? 0.1 : target.getVelocity().getY());
            target.setVelocity(velocity);
        }
    }
}