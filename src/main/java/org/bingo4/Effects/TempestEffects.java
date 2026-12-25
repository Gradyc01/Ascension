package org.bingo4.Effects;

import org.bingo4.Bingo4;
import org.bingo4.Interfaces.AbilityDamageHandler;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TargetFinder;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

/**
 * Telegraphed storm. A blue cylinder charges up around a location for {@code windupSeconds},
 * then every living entity still inside it (except the caster) is hit with {@link NatureWrath}.
 */
public class TempestEffects implements AbilityDamageHandler {
    // Area
    private static final double REACH_HEIGHT = 4.0;   // how far above the location targets are hit (also cylinder height)
    private static final double REACH_BELOW = 2.0;    // and below

    // Visual tuning
    private static final double POINT_SPACING = 0.6;  // blocks between particles on a ring
    private static final double RING_GAP = 1.0;       // vertical blocks between rings
    private static final int DRAW_INTERVAL = 2;       // ticks between redraws
    private static final int SPIRALS = 4;
    private static final Particle.DustOptions BLUE = new Particle.DustOptions(Color.fromRGB(30, 110, 255), 1.5f);
    private static final Particle.DustOptions LIGHT_BLUE = new Particle.DustOptions(Color.fromRGB(130, 210, 255), 1.2f);

    private static final int SMITE_SECONDS = 1;

    private final PlayerData caster;
    private final Player player;
    private final World world;
    private final Location center;
    private final double radius;
    private final int windupTicks;
    private final float volume;

    /**
     * @param loc           centre of the storm (e.g. where the trident landed)
     * @param radius        radius of the area in blocks (X)
     * @param windupSeconds charge time before the smite (Y)
     */
    public TempestEffects(PlayerData caster, Location loc, double radius, double windupSeconds) {
        this.caster = caster;
        player = caster.getPlayer();
        center = loc.clone();
        world = center.getWorld();
        this.radius = radius;
        this.windupTicks = Math.max(1, (int) Math.round(windupSeconds * 20));
        volume = (float) Math.max(1.5, radius / 8.0); // volume above 1 carries further
        start();
    }

    private void start() {
        world.playSound(center, Sound.BLOCK_BEACON_ACTIVATE, volume, 0.6f);
        world.playSound(center, Sound.ITEM_TRIDENT_RIPTIDE_3, volume, 0.5f);
        loop();
    }

    private void loop() {
        new BukkitRunnable() {
            int tick = 0;
            int nextBeep = 0;

            public void run() {
                if (!caster.checkState(PlayerData.STATE_ALIVE) || !player.isOnline()) {
                    canceled();
                    cancel();
                    return;
                }
                if (tick >= windupTicks) {
                    stop();
                    cancel();
                    return;
                }

                double progress = tick / (double) windupTicks;
                if (tick % DRAW_INTERVAL == 0) draw(progress, tick);

                // Beeps get faster and higher as the charge builds
                if (tick >= nextBeep) {
                    float pitch = (float) (0.5 + 1.5 * progress);
                    world.playSound(center, Sound.BLOCK_NOTE_BLOCK_CHIME, volume, pitch);
                    world.playSound(center, Sound.BLOCK_BEACON_AMBIENT, volume, pitch);
                    nextBeep = tick + Math.max(2, (int) Math.round(10 * (1.0 - progress)));
                }
                tick++;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    /** The wind up is over: smite everyone still inside. */
    private void stop() {
        world.strikeLightningEffect(center);
        world.playSound(center, Sound.ITEM_TRIDENT_THUNDER, volume, 0.8f);
        world.playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, volume, 0.7f);

        List<LivingEntity> targets = TargetFinder.getInCylinder(center, radius, REACH_HEIGHT, REACH_BELOW,
                this::canSmite);
        for (LivingEntity target : targets) {
            new NatureWrath(target, caster, SMITE_SECONDS, this);
        }
    }

    private void canceled() {
        world.playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, volume, 1.0f);
    }

    private boolean canSmite(LivingEntity entity) {
        if (entity.equals(player) || entity.isDead() || entity instanceof ArmorStand) return false;
        if (entity instanceof Player p) {
            if (p.getGameMode() == GameMode.SPECTATOR) return false;
            PlayerData data = PlayerUtil.getPlayerData(p);
            return data == null || data.checkState(PlayerData.STATE_ALIVE);
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Visuals
    // ------------------------------------------------------------------

    /** Outline on the floor and roof, rings that fill the wall from the bottom up, and rising spirals. */
    private void draw(double progress, int tick) {
        ring(0.1, BLUE);
        ring(REACH_HEIGHT, BLUE);

        double filled = REACH_HEIGHT * progress;
        for (double y = RING_GAP; y <= filled; y += RING_GAP) {
            ring(y, BLUE);
        }

        for (int i = 0; i < SPIRALS; i++) {
            double base = 2 * Math.PI * i / SPIRALS + tick * 0.08;
            for (double y = 0; y <= REACH_HEIGHT; y += 0.25) {
                dot(base + y * 0.5, y, LIGHT_BLUE);
            }
        }
    }

    private void ring(double y, Particle.DustOptions dust) {
        int points = (int) Math.clamp(2 * Math.PI * radius / POINT_SPACING, 12, 160);
        for (int i = 0; i < points; i++) {
            dot(2 * Math.PI * i / points, y, dust);
        }
    }

    private void dot(double angle, double y, Particle.DustOptions dust) {
        // force = true so the warning is visible from further than 32 blocks
        world.spawnParticle(Particle.DUST,
                center.getX() + Math.cos(angle) * radius,
                center.getY() + y,
                center.getZ() + Math.sin(angle) * radius,
                1, 0, 0, 0, 0, dust, true);
    }

    @Override
    public double setAbilityDamage(LivingEntity attacker, LivingEntity victim, boolean isPlayerVictim, boolean isPlayerAttacker) {
        if (isPlayerVictim) {
            return 10;
        }
        return 16;
    }
}