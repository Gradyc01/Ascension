package org.bingo4.Effects;

import net.kyori.adventure.text.Component;
import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Charges a trident (durability bar refills while a cooldown stops it being thrown), then gives a window to
 * throw it. Wherever it lands, everything nearby is stunned.
 *
 * Like the other effects, the timeline only advances while the player is online.
 */
public class TridentStunTimeline {
    private static final double TEXT_RANGE = 20.0;
    private static final String MODIFIER_ID = "trident_stun";
    private static final Particle.DustOptions BLUE = new Particle.DustOptions(Color.fromRGB(30, 110, 255), 1.3f);
    private static final Particle.DustOptions LIGHT_BLUE = new Particle.DustOptions(Color.fromRGB(130, 210, 255), 1.0f);

    private static final Set<UUID> ACTIVE = new HashSet<>();                        // by player
    private static final Map<UUID, TridentStunTimeline> THROWN = new HashMap<>();  // by trident entity
    private static final Set<UUID> STUNNED = new HashSet<>();

    private final PlayerData playerData;
    private final UUID uuid;
    private final ItemStack template; // the charging trident, used for its cooldown group and durability
    private final int slot;
    private final int chargeTicks;
    private final int readyTicks;

    private BukkitTask task;
    private boolean charged;
    private boolean finished;

    public TridentStunTimeline(PlayerData playerData, ItemStack item, int slot, double chargeSeconds,
                               int readySeconds) {
        this.playerData = playerData;
        uuid = playerData.getPlayer().getUniqueId();
        template = item.clone();
        this.slot = slot;
        chargeTicks = Math.max(1, (int) Math.round(chargeSeconds * 20));
        readyTicks = readySeconds * 20;
        if (!ACTIVE.add(uuid)) return; // already charging / charged
        start();
    }

    private void start() {
        Player player = playerData.getPlayer();
        player.clearActiveItem();
        player.setCooldown(template, chargeTicks);
        setDamage(player, maxDamage() - 1);

        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_CONDUIT_ACTIVATE, 1.5f, 1.2f);
        loop();
    }

    private void loop() {
        task = new BukkitRunnable() {
            int tick = 0;

            public void run() {
                Player player = playerData.getPlayer();

                if (PlayerUtil.getPlayerData(player) != playerData
                        || !playerData.checkState(PlayerData.STATE_ALIVE)) {
                    canceled();
                    return;
                }
                if (!player.isOnline()) return; // time only passes while online

                if (tick < chargeTicks) {
                    charge(player, tick);
                } else {
                    int left = readyTicks - (tick - chargeTicks);
                    if (tick == chargeTicks) ready(player);
                    if (left <= 0) {
                        stop();
                        return;
                    }
                    hold(player, tick, left);
                }
                tick++;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    private void charge(Player player, int tick) {
        double progress = tick / (double) chargeTicks;
        setDamage(player, (int) Math.round((maxDamage() - 1) * (1.0 - progress)));

        // Two dots that spiral up the body, faster as it charges
        Location base = player.getLocation();
        double angle = tick * (0.2 + 0.4 * progress);
        for (int i = 0; i < 2; i++) {
            double a = angle + Math.PI * i;
            dust(player.getWorld(), base.clone().add(Math.cos(a), 2.0 * progress, Math.sin(a)), 3, 0.05, BLUE);
        }

        if (tick % 5 == 0) {
            float pitch = (float) (0.5 + 1.5 * progress);
            player.getWorld().playSound(base, Sound.BLOCK_NOTE_BLOCK_CHIME, 1.2f, pitch);
            TextUtil.sendActionBar(player, chargeBar(progress), 30);
        }
    }

    private void ready(Player player) {
        charged = true;
        setDamage(player, 0);
        player.setCooldown(template, 0);
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_TRIDENT_THUNDER, 1.0f, 1.6f);
        announce(player, TextUtil.makeText(player.getName() + "'s trident is charged!", TextUtil.AQUA));
    }

    private void hold(Player player, int tick, int ticksLeft) {
        if (tick % 4 == 0) {
            dust(player.getWorld(), player.getLocation().add(0, 1, 0), 6, 0.4, LIGHT_BLUE);
        }
        if (ticksLeft % 20 == 0) {
            TextUtil.sendActionBar(player, TextUtil.makeText(
                    "Throw your trident! (" + TextUtil.formatTime(ticksLeft / 20) + "s)", TextUtil.AQUA), 30);
        }
    }

    private void stop() {
        Player player = playerData.getPlayer();
        player.sendMessage(TextUtil.makeText("Your trident lost its charge", TextUtil.GRAY));
        player.playSound(player.getLocation(), Sound.BLOCK_CONDUIT_DEACTIVATE, 1.0f, 1.0f);
        end();
    }

    private void canceled() {
        end();
    }

    public boolean canFireShot() {
        return charged && !finished;
    }

    public boolean isActive() {
        return !finished;
    }

    /** Call when the charged trident is thrown. */
    public void shotFired(Trident trident) {
        if (!canFireShot()) return;
        end();
        trident.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED); // syncAll gives the item back
        UUID tridentId = trident.getUniqueId();
        THROWN.put(tridentId, this);
        trident.getWorld().playSound(trident.getLocation(), Sound.ITEM_TRIDENT_RIPTIDE_1, 1.5f, 1.2f);

        // Blue trail until it hits something (or 10 seconds pass)
        new BukkitRunnable() {
            int tick = 0;

            public void run() {
                if (!THROWN.containsKey(tridentId) || !trident.isValid() || tick++ > 200) {
                    if (THROWN.remove(tridentId) != null) trident.remove(); // never hit anything
                    cancel();
                    return;
                }
                dust(trident.getWorld(), trident.getLocation(), 4, 0.1, BLUE);
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    private void end() {
        if (finished) return;
        finished = true;
        ACTIVE.remove(uuid);
        if (task != null) task.cancel();

        Player player = playerData.getPlayer();
        if (!charged && player.isOnline()) player.setCooldown(template, 0);
        setDamage(player, 0);

        // A tick later, so the throw has finished before the ability cooldown is put back
        new BukkitRunnable() {
            public void run() {
                playerData.getPlayerAbilities().syncAll();
            }
        }.runTaskLater(Bingo4.getInstance(), 1);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static void dust(World world, Location at, int count, double spread, Particle.DustOptions dust) {
        world.spawnParticle(Particle.DUST, at, count, spread, spread, spread, 0, dust);
    }

    private static void announce(Player source, Component text) {
        for (Player nearby : source.getWorld().getPlayers()) {
            if (nearby.getLocation().distanceSquared(source.getLocation()) <= TEXT_RANGE * TEXT_RANGE) {
                nearby.sendMessage(text);
            }
        }
    }

    private static Component chargeBar(double progress) {
        int filled = (int) Math.round(20 * progress);
        return TextUtil.makeText("|".repeat(filled), TextUtil.AQUA)
                .append(TextUtil.makeText("|".repeat(20 - filled), TextUtil.DARK_GRAY));
    }

    private int maxDamage() {
        return template.getType().getMaxDurability();
    }

    private void setDamage(Player player, int damage) {
        ItemStack item = player.getInventory().getItem(slot);
        if (item == null || item.getType() != template.getType()
                || !(item.getItemMeta() instanceof Damageable meta)) return;

        meta.setDamage(damage);
        item.setItemMeta(meta);
        player.getInventory().setItem(slot, item);
    }
}