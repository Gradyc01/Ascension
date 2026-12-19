package org.bingo4.Effects;

import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import static java.util.logging.Level.WARNING;

/**
 * Charges a bow (its durability bar refills from empty to full while a vanilla cooldown stops it being shot),
 * then the bow loses a chunk of durability every few seconds until it breaks. The bow breaking is the end of the ability.
 * The shot itself is handled elsewhere: call {@link #shotFired()} when the fireball is released to end the ability early.
 *
 * This class only changes the bow's durability and cooldown. It never removes or replaces the item.
 * Like the other effects, the timeline only advances while the player is online.
 */
public class UnreleasedOrdnanceEffects {
    private static final Set<UUID> ACTIVE = new HashSet<>();

    private final PlayerData playerData;
    private final UUID uuid;
    private final int slot;

    private final int maxDamage;
    private final int chargeTicks;
    private final int stepTicks;
    private final int damagePerStep;

    private BukkitTask task;
    private int currentDamage;
    private boolean charged;



    private boolean finished;

    /**
     * @param item            the bow, used to read its max durability (must have Damageable meta)
     * @param slot            the inventory slot the bow lives in (it is always read from here)
     * @param chargeSeconds   how long the charge animation lasts (X)
     * @param durationSeconds how long a full bow lasts before it breaks (Y)
     * @param stepSeconds     how often the bow takes damage (Z); each step costs maxDurability * Z / Y
     *                        (Y = 20, Z = 2 gives the 10% per 2 seconds)
     */
    public UnreleasedOrdnanceEffects(PlayerData playerData, ItemStack item, int slot, double chargeSeconds,
                              double durationSeconds, double stepSeconds) {
        this.playerData = playerData;
        this.slot = slot;
        Player player = playerData.getPlayer();
        uuid = player.getUniqueId();

        maxDamage = item.getItemMeta() instanceof Damageable meta ? resolveMaxDamage(item, meta) : 0;
        chargeTicks = Math.max(1, (int) Math.round(chargeSeconds * 20));
        stepTicks = Math.max(1, (int) Math.round(stepSeconds * 20));
        damagePerStep = Math.max(1, (int) Math.ceil(maxDamage * stepSeconds / durationSeconds));

        if (maxDamage <= 0) {
            TextUtil.debugText("[UnreleasedOrdnance] " + player.getName() + ": item has no durability, ability not started.", WARNING);
            return;
        }
        if (!ACTIVE.add(uuid)) return; // already charging / charged
        start();
    }

    private void start() {
        Player player = playerData.getPlayer();
        currentDamage = maxDamage - 1; // empty bar, but not broken
        setDamage(player, currentDamage);

        // Stop any draw in progress and block shooting for exactly as long as the charge takes
        player.clearActiveItem();
        ItemStack item = player.getInventory().getItem(slot);
        if (item != null) {
            player.setCooldown(item, chargeTicks);
        }

        player.playSound(player.getLocation(), Sound.ITEM_FIRECHARGE_USE, 1.0f, 0.6f);
        loop();
    }

    private void loop() {
        task = new BukkitRunnable() {
            int tick = 0; // online ticks since activation

            public void run() {
                Player player = playerData.getPlayer();

                // PlayerData was replaced by a game reset: nothing left to clean up
                if (PlayerUtil.getPlayerData(player) != playerData) {
                    finished = true;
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

                if (tick < chargeTicks) {
                    charge(player, tick);
                } else {
                    int sinceCharged = tick - chargeTicks;
                    if (sinceCharged == 0) ready(player);
                    if (sinceCharged > 0 && sinceCharged % stepTicks == 0 && !decay(player)) {
                        stop();
                        cancel();
                        return;
                    }
                }
                tick++;
            }
        }.runTaskTimer(Bingo4.getInstance(), 0, 1);
    }

    // ------------------------------------------------------------------
    // Phases
    // ------------------------------------------------------------------

    /** Refills the durability bar a little every tick and ticks faster in pitch as it fills. */
    private void charge(Player player, int tick) {
        double progress = tick / (double) chargeTicks;
        currentDamage = (int) Math.round((maxDamage - 1) * (1.0 - progress));
        setDamage(player, currentDamage);

        if (tick % 4 == 0) {
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.8f, (float) (0.5 + 1.5 * progress));
        }
        // Cooldowns aren't saved on logout, so put it back if the player relogged mid charge
        ItemStack bow = player.getInventory().getItem(slot);
        if (bow != null && !player.hasCooldown(bow)) {
            player.setCooldown(bow, chargeTicks - tick);
        }
    }

    /** The bar is full: from here the bow can be shot. */
    private void ready(Player player) {
        charged = true;
        currentDamage = 0;
        setDamage(player, 0);
        player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.5f);
    }

    /** One chunk of damage. @return false once the bow has broken. */
    private boolean decay(Player player) {
        currentDamage += damagePerStep;
        if (currentDamage >= maxDamage) return false;

        setDamage(player, currentDamage);
        float pitch = (float) (0.5 + 1.5 * currentDamage / maxDamage); // creeps up as it nears breaking
        player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 0.8f, pitch);
        return true;
    }

    // ------------------------------------------------------------------
    // Ending
    // ------------------------------------------------------------------

    /** The bow broke: the ability ran its course. */
    private void stop() {
        Player player = playerData.getPlayer();
        player.sendMessage(TextUtil.makeText("Your ordnance has expired", TextUtil.GRAY));
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0f, 1.0f);
        end();
    }

    /** Aborted (death...). */
    private void canceled() {
        end();
    }

    /** Call when the fireball has been released: the ability is finished. */
    public void shotFired() {
        if (finished) return;
        if (task != null) task.cancel();
        end();
    }

    /** True once the bow is fully charged and the ability hasn't ended yet. */
    public boolean canFireShot() {
        return charged && !finished;
    }

    private void end() {
        if (finished) return;
        finished = true;
        ACTIVE.remove(uuid);
        playerData.getPlayerAbilities().syncAll();
        // Cancelled mid charge: don't leave the player locked out of the bow
        Player player = playerData.getPlayer();
        if (!charged && player != null && player.isOnline()) {
            ItemStack bow = player.getInventory().getItem(slot);
            if (bow != null) player.setCooldown(bow, 0);
        }
    }

    // ------------------------------------------------------------------
    // Bow helpers
    // ------------------------------------------------------------------

    private void setDamage(Player player, int damage) {
        PlayerInventory inv = player.getInventory();
        ItemStack bow = inv.getItem(slot);
        if (bow == null || !(bow.getItemMeta() instanceof Damageable meta)) return;

        meta.setDamage(Math.clamp(damage, 0, maxDamage - 1));
        bow.setItemMeta(meta);
        inv.setItem(slot, bow);
    }

    private static int resolveMaxDamage(ItemStack item, Damageable meta) {
        return meta.hasMaxDamage() ? meta.getMaxDamage() : item.getType().getMaxDurability();
    }
}