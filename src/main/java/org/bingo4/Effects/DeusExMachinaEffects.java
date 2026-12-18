package org.bingo4.Effects;

import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The caster is so enraged that they take no knockback and (practically) no damage for {@code seconds}:
 * a full knockback resistance modifier (managed by PlayerAttributes so it survives relogs correctly)
 * plus Resistance V, with dripping lava radiating off them the whole time.
 *
 * The countdown only advances while the player is online. That keeps it in step with the potion effect
 * (which also only ticks while online) so nobody comes back to leftover invincibility.
 */
public class DeusExMachinaEffects {
    private static final String MODIFIER_ID = "deus_ex_machina";
    private static final int RESISTANCE_AMPLIFIER = 4; // Resistance V

    // Aura tuning
    private static final int DRIPS_PER_TICK = 6;
    private static final double AURA_RADIUS = 0.7;
    private static final double AURA_HEIGHT = 2.0;

    /** Players that are currently enraged, so a second activation can't overlap the first. */
    private static final Set<UUID> ACTIVE = new HashSet<>();

    private final PlayerData playerData;
    private final int seconds;
    private final UUID uuid;

    public DeusExMachinaEffects(PlayerData playerData, int seconds) {
        this.playerData = playerData;
        this.seconds = seconds;
        uuid = playerData.getPlayer().getUniqueId();
        if (!ACTIVE.add(uuid)) return; // already enraged
        start();
    }

    private void start() {
        Player player = playerData.getPlayer();
        playerData.getPlayerAttributes().addModifier(
                MODIFIER_ID, Attribute.KNOCKBACK_RESISTANCE, 1.0, AttributeModifier.Operation.ADD_NUMBER);
        addResistance(player, seconds * 20);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_RAVAGER_ROAR, 1.0f, 0.7f);
        loop();
    }

    private void loop() {
        new BukkitRunnable() {
            int ticksLeft = seconds * 20;

            public void run() {
                Player player = playerData.getPlayer();

                // PlayerData was replaced by a game reset: nothing to clean up, the reset already did it
                if (PlayerUtil.getPlayerData(player) != playerData) {
                    ACTIVE.remove(uuid);
                    cancel();
                    return;
                }
                if (!playerData.checkState(PlayerData.STATE_ALIVE)) {
                    canceled();
                    cancel();
                    return;
                }
                if (!player.isOnline()) return; // time only passes while online

                if (ticksLeft <= 0) {
                    stop();
                    cancel();
                    return;
                }
                if (ticksLeft % 20 == 0) ensureResistance(player, ticksLeft);

                drip(player);
                ticksLeft--;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    private void stop() {
        Player player = playerData.getPlayer();
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 1.0f, 0.8f);
        cleanup();
    }

    private void canceled() {
        cleanup();
    }

    private void cleanup() {
        ACTIVE.remove(uuid);
        playerData.getPlayerAttributes().removeModifier(MODIFIER_ID);

        Player player = playerData.getPlayer();
        if (player != null && player.isOnline()) {
            PotionEffect current = player.getPotionEffect(PotionEffectType.RESISTANCE);
            if (current != null && current.getAmplifier() == RESISTANCE_AMPLIFIER) {
                player.removePotionEffect(PotionEffectType.RESISTANCE);
            }
        }
    }

    // ------------------------------------------------------------------
    // Effects
    // ------------------------------------------------------------------

    private void addResistance(Player player, int ticks) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, ticks, RESISTANCE_AMPLIFIER, false, false));
    }

    /** Something else (milk, a clear-effects call...) may have removed the potion: put it back for the time left. */
    private void ensureResistance(Player player, int ticksLeft) {
        PotionEffect current = player.getPotionEffect(PotionEffectType.RESISTANCE);
        if (current == null || current.getAmplifier() < RESISTANCE_AMPLIFIER || current.getDuration() < ticksLeft) {
            addResistance(player, ticksLeft);
        }
    }

    /** Lava dripping off the whole body. */
    private void drip(Player player) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        World world = player.getWorld();
        Location base = player.getLocation();

        for (int i = 0; i < DRIPS_PER_TICK; i++) {
            double angle = rng.nextDouble() * 2 * Math.PI;
            double r = AURA_RADIUS * (0.4 + 0.6 * rng.nextDouble());
            double y = rng.nextDouble() * AURA_HEIGHT;
            world.spawnParticle(Particle.DRIPPING_LAVA,
                    base.getX() + Math.cos(angle) * r,
                    base.getY() + y,
                    base.getZ() + Math.sin(angle) * r,
                    1, 0, 0, 0, 0);
        }
    }
}