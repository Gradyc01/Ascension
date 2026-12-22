package org.bingo4.Player.Data;

import net.kyori.adventure.sound.Sound;
import org.bingo4.Bingo4;
import org.bingo4.Items.CustomItemTags;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Player.Cooldowns.PlayerCooldowns;
import org.bingo4.Utility.SoundUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import static net.kyori.adventure.sound.Sound.sound;
import static org.bingo4.Items.CustomItemTags.LOCKED_SLOT;
import static org.bingo4.Items.CustomItemTags.apply;

/**
 * Handles every Ability a single player owns: registering/unregistering them, tracking
 * charges, starting recharge cooldowns and keeping the inventory item in sync.
 *
 * Model:
 *  - PlayerAbilities is the source of truth for charges. The item's stack amount is only
 *    a visual representation of it and is rewritten whenever the state changes.
 *  - Each ability lives in a fixed inventory slot chosen at registration. That slot is
 *    locked elsewhere, so the item is always found by slot index, never searched for.
 *  - A player owns at most one registration per Ability (matching PlayerCooldowns, which
 *    allows one cooldown per CooldownAble per player).
 *  - While charges < max, ONE recharge cooldown runs in PlayerCooldowns. When it finishes
 *    the player gains a charge and, if still below max, the next recharge starts.
 *  - With charges > 0 the slot holds the normal ability item (amount = charges).
 *    With 0 charges it holds the "on cooldown" item (Ability#getCooldownResult).
 *
 * Main thread only.
 */
public class PlayerAbilities {

    private static final NamespacedKey PLAYER_ABILITY_KEY = new NamespacedKey(Bingo4.getInstance(), "player_ability");

    private final PlayerData playerData;
    private final Bingo4 plugin = Bingo4.getInstance();

    private final Map<Ability, AbilitySlot> abilities = new LinkedHashMap<>();
    private record PendingCooldown(Ability ability, int remainingPercentage) {}
    private static final Comparator<PendingCooldown> SHORTEST_FIRST = Comparator.comparingInt(PendingCooldown::remainingPercentage);

    /** Runtime state of one registered ability. */
    private static final class AbilitySlot {
        final Ability ability;
        final String id;           // unique id written into the item's PersistentDataContainer
        final int inventorySlot;   // fixed PlayerInventory slot this ability lives in
        int charges;

        AbilitySlot(Ability ability, String id, int inventorySlot, int charges) {
            this.ability = ability;
            this.id = id;
            this.inventorySlot = inventorySlot;
            this.charges = charges;
        }
    }

    public PlayerAbilities(PlayerData playerData) {
        this.playerData = playerData;
    }

    // ------------------------------------------------------------------
    // Registering / unregistering
    // ------------------------------------------------------------------

    /**
     * Registers an ability with full charges and places its item in the given inventory
     * slot, overwriting whatever is there.
     *
     * @return false if the ability was already registered (nothing is changed).
     */
    public boolean registerAbility(Ability ability, int inventorySlot) {
        return registerAbility(ability, inventorySlot, 0);
    }

    public boolean registerAbility(Ability ability, int inventorySlot, int startingCharges) {
        if (abilities.containsKey(ability)) return false;

        int charges = Math.clamp(startingCharges, 0, ability.getMaxCharges());
        String id = playerData.getPlayer().getName() + "-" + UUID.randomUUID();
        AbilitySlot slot = new AbilitySlot(ability, id, inventorySlot, charges);
        abilities.put(ability, slot);

        checkCooldown(slot); // starting below max charges needs a recharge running
        syncItem(slot);
        return true;
    }

    /** Unregisters an ability: clears its inventory slot and silently cancels its cooldown. */
    public boolean unregisterAbility(Ability ability) {
        return unregisterAbility(ability, true);
    }

    /**
     * @param removeItem false leaves the (now unusable) item in its slot.
     * @return false if the ability wasn't registered.
     */
    public boolean unregisterAbility(Ability ability, boolean removeItem) {
        AbilitySlot slot = abilities.remove(ability);
        if (slot == null) return false;

        cooldowns().cancelCooldown(playerData, ability); // silent: no uponFinished, no charge

        Player player = onlinePlayer();
        if (player != null && removeItem) {
            player.getInventory().setItem(slot.inventorySlot, null);
        }
        return true;
    }

    /** Unregisters everything (player leaves, game ends...). */
    public void unregisterAll() {
        for (Ability ability : new ArrayList<>(abilities.keySet())) {
            unregisterAbility(ability);
        }
    }

    // ------------------------------------------------------------------
    // Using
    // ------------------------------------------------------------------

    /**
     * Attempts to spend one charge. Fails if the ability isn't registered, the item isn't
     * this player's registered item, or there are no charges left. On success the recharge
     * cooldown is started if needed and the item is updated (becoming the "on cooldown"
     * item when it was the last charge).
     */
    public boolean tryUse(Ability ability, ItemStack item, boolean syncItem) {
        AbilitySlot slot = abilities.get(ability);
        if (slot == null) return false;
        if (!slot.id.equals(getAbilityId(item))) return false; // someone else's / unregistered item
        if (slot.charges <= 0) return false;
        if (playerData.getPlayer().hasCooldown(item)) return false;

        slot.charges--;
        checkCooldown(slot);
        if (syncItem) {
            syncItem(slot);
        }
        return true;
    }

    public boolean tryUse(Ability ability) {
        if (!hasAbility(ability)) return false;
        AbilitySlot slot = abilities.get(ability);
        if (slot == null) return false;

        return tryUse(ability, playerData.getPlayer().getInventory().getItem(slot.inventorySlot),true);
    }

    // ------------------------------------------------------------------
    // Cooldown handling
    // ------------------------------------------------------------------

    /**
     * Starts a recharge cooldown if the ability is missing charges and none is running,
     * or silently cancels the running one if the ability is already full.
     */
    private void checkCooldown(AbilitySlot slot) {
        Ability ability = slot.ability;
        PlayerCooldowns cooldowns = cooldowns();

        if (slot.charges >= ability.getMaxCharges()) {
            cooldowns.cancelCooldown(playerData, ability);
            return;
        }
        if (cooldowns.hasCooldown(playerData, ability)) return;

        int ticks = ability.getCooldownTicks(playerData);
        if (ticks <= 0) { // no recharge time at all: instantly full
            slot.charges = ability.getMaxCharges();
            return;
        }
        cooldowns.addCooldown(playerData, ability, ticks);
    }

    /**
     * Called by Ability#uponFinished (i.e. from PlayerCooldowns) when a recharge completes,
     * whether naturally or because cooldownFinished() was called early. Grants a charge,
     * starts the next recharge if still not full, and swaps the "on cooldown" item back to
     * the real ability item.
     */
    public void onCooldownFinished(Ability ability) {
        AbilitySlot slot = abilities.get(ability);
        if (slot == null) return; // unregistered in the meantime

        slot.charges = Math.min(ability.getMaxCharges(), slot.charges + 1);

        checkCooldown(slot);
        syncItem(slot);
        playerData.getPlayerScoreboard().updateAbilities();

        if (slot.charges == 1) {
            SoundUtil.playHighPitchPling(playerData.getPlayer());
            playerData.getPlayer().sendMessage(ability.getAbilityReadyMessage());
            TextUtil.sendActionBar(playerData.getPlayer(), ability.getAbilityReadyMessage(), 40);
        }
    }

    /** Percent of the current recharge still remaining (100 = just started, 0 = done / none). */
    public double getCooldownPercentage(Ability ability) {
        return cooldowns().getCooldownElapsedPercentage(playerData, ability);
    }

    /** Ticks remaining of the current recharge still remaining (100 = just started, 0 = done / none). */
    public int getTicksRemaining(Ability ability) {
        return cooldowns().getRemainingTicks(playerData, ability);
    }

    /** Percent of the current recharge still remaining (100 = just started, 0 = done / none). */
    public String getSecondsRemaining(Ability ability) {
        return String.format("%.1f", (double) cooldowns().getRemainingTicks(playerData, ability) / 20);
    }

    // ------------------------------------------------------------------
    // Charges / queries
    // ------------------------------------------------------------------

    public boolean hasAbility(Ability ability) {
        return abilities.containsKey(ability);
    }

    public int getPlayerInventorySlotNum(Ability ability) {
        if (hasAbility(ability)) {
            return abilities.get(ability).inventorySlot;
        }
        return -1;
    }

    public Set<Ability> getRegisteredAbilities() {
        return Collections.unmodifiableSet(abilities.keySet());
    }

    public void processListener(Consumer<Ability> action) {
        getRegisteredAbilities().forEach(action);
    }

    public int getCharges(Ability ability) {
        AbilitySlot slot = abilities.get(ability);
        return slot == null ? 0 : slot.charges;
    }

    /** Registered with no charges, i.e. the slot holds the "on cooldown" item. */
    public boolean isOnCooldown(Ability ability) {
        AbilitySlot slot = abilities.get(ability);
        return slot != null && slot.charges <= 0;
    }

    /** A recharge is currently running (true even while some charges are still usable). */
    public boolean isRecharging(Ability ability) {
        return hasAbility(ability) && cooldowns().hasCooldown(playerData, ability);
    }

    public boolean setCharges(Ability ability, int charges) {
        AbilitySlot slot = abilities.get(ability);
        if (slot == null) return false;

        slot.charges = Math.max(0, Math.min(ability.getMaxCharges(), charges));
        checkCooldown(slot);
        syncItem(slot);
        return true;
    }

    public boolean addCharges(Ability ability, int amount) {
        AbilitySlot slot = abilities.get(ability);
        return slot != null && setCharges(ability, slot.charges + amount);
    }

    /** Abilities that are out of charges and recharging, soonest-to-finish first. */
    public List<Ability> getAbilitiesOnCooldown() {
        PlayerCooldowns cooldowns = cooldowns();
        List<PendingCooldown> pending = new ArrayList<>(abilities.size());

        for (AbilitySlot slot : abilities.values()) {
            if (slot.charges > 0) continue;                       // already has a charge
            double remaining = cooldowns.getCooldownPercentage(playerData, slot.ability);
            if (remaining > 0) pending.add(new PendingCooldown(slot.ability, (int) remaining)); // -1 = no cooldown, 0 = done
        }

        pending.sort(SHORTEST_FIRST);
        List<Ability> result = new ArrayList<>(pending.size());
        for (PendingCooldown p : pending) result.add(p.ability());
        return result;
    }

    // ------------------------------------------------------------------
    // Item syncing
    // ------------------------------------------------------------------

    /**
     * Re-syncs every registered ability's item with its state. Call when the player joins
     * or respawns (charges keep changing while they're offline/dead and no item is written).
     */
    public void syncAll() {
        for (AbilitySlot slot : new ArrayList<>(abilities.values())) {
            syncItem(slot);
        }
    }

    /**
     * Re-syncs ability's item with its state. Call when the player joins
     * or respawns (charges keep changing while they're offline/dead and no item is written).
     */
    public void syncAbility(Ability ability) {
        AbilitySlot slot = abilities.get(ability);
        if (slot == null) return;
        syncItem(slot);
    }

    /**
     * Writes the item for this slot's current state into its fixed inventory slot: the real
     * item with amount = charges, or the "on cooldown" item when out of charges.
     */
    private void syncItem(AbilitySlot slot) {
        Player player = onlinePlayer();
        if (player == null) return;

        PlayerInventory inv = player.getInventory();
        ItemStack desired = buildItem(slot);
        ItemStack existing = inv.getItem(slot.inventorySlot);

        if (existing != null && existing.isSimilar(desired)) {
            existing.setAmount(desired.getAmount()); // same item, only the amount changes
            inv.setItem(slot.inventorySlot, existing);
        } else {
            inv.setItem(slot.inventorySlot, desired); // ready <-> on cooldown swap
        }
    }

    private ItemStack buildItem(AbilitySlot slot) {
        ItemStack item;
        if (slot.charges > 0){
            item = slot.ability.getResult(playerData);
            item.setAmount(Math.max(1, slot.charges));
        } else {
            item = slot.ability.getCooldownResult(playerData);
        }

        tagItem(item, slot.id);
        apply(item, LOCKED_SLOT);
        return item;
    }

    // ------------------------------------------------------------------
    // Item tagging
    // ------------------------------------------------------------------

    private static void tagItem(ItemStack item, String abilityId) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(PLAYER_ABILITY_KEY, PersistentDataType.STRING, abilityId);
        item.setItemMeta(meta);
    }

    /** @return the registration id stored on the item, or null if it isn't a registered ability item. */
    public static String getAbilityId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(PLAYER_ABILITY_KEY, PersistentDataType.STRING);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private Player onlinePlayer() {
        Player player = playerData.getPlayer();
        return (player != null && player.isOnline()) ? player : null;
    }

    private PlayerCooldowns cooldowns() {
        return plugin.getTimeline().getPlayerCooldowns();
    }
}