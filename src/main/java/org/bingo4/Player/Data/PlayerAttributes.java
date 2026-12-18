package org.bingo4.Player.Data;

import org.bingo4.Bingo4;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Owns every attribute modifier that abilities / effects put on a player, so they can't outlive what put them there.
 *
 * Model:
 *  - Callers register a modifier under an id ("deus_ex_machina"). PlayerAttributes is the source of truth;
 *    the modifier on the live Player is only a mirror of it.
 *  - Modifiers are added as TRANSIENT, so the server never saves them with the player. Relogging therefore drops
 *    them, and {@link #updatePlayer()} (called from PlayerData#reInitPlayer) puts back the ones that should still exist.
 *  - Every key we create is "bingo4:pa_<id>". Sweeps only touch keys with that prefix, so modifiers that come
 *    from armor / items / other systems are never removed by accident.
 *
 * Lifecycle:
 *  - new PlayerData / game reset  -> constructor sweeps leftovers, {@link #clear()} forgets everything
 *  - player leaves                -> {@link #onLeave()} strips the live player but remembers what was active
 *  - player rejoins (reInitPlayer)-> {@link #updatePlayer()} re-applies what is still active
 *  - effect ends while offline    -> {@link #removeModifier(String)} drops it from memory, so it's not re-applied
 *
 * Main thread only.
 */
public class PlayerAttributes implements PlayerDataObservers {

    private static final String KEY_PREFIX = "pa_";
    private static final String NAMESPACE = Bingo4.getInstance().getName().toLowerCase(Locale.ROOT);

    private record Entry(Attribute attribute, AttributeModifier modifier) {}

    private final PlayerData playerData;
    private final Map<String, Entry> modifiers = new LinkedHashMap<>(); // id -> modifier that should be on the player

    public PlayerAttributes(PlayerData playerData) {
        this.playerData = playerData;
        stripOwned(onlinePlayer()); // leftovers from a previous game / crash
    }

    // ------------------------------------------------------------------
    // Adding / removing
    // ------------------------------------------------------------------

    /**
     * Registers a modifier and applies it right away (if the player is online).
     * Using an id that already exists replaces the old modifier. The id must be unique per source,
     * even across different attributes.
     */
    public void addModifier(String id, Attribute attribute, double amount, AttributeModifier.Operation operation) {
        Entry previous = modifiers.get(id);
        if (previous != null) detach(previous);

        Entry entry = new Entry(attribute, new AttributeModifier(keyFor(id), amount, operation));
        modifiers.put(id, entry);
        attach(entry);
    }

    /**
     * Removes a modifier from memory and from the player.
     * Safe to call while the player is offline: it simply won't be re-applied when they come back.
     * @return false if no modifier with that id was registered.
     */
    public boolean removeModifier(String id) {
        Entry entry = modifiers.remove(id);
        if (entry == null) return false;
        detach(entry);
        return true;
    }

    public boolean hasModifier(String id) {
        return modifiers.containsKey(id);
    }

    /** Forgets everything and strips every modifier we own from the player. Use on lobby reset / new game. */
    public void clear() {
        modifiers.clear();
        stripOwned(playerData.getPlayer());
    }

    /** Strips every modifier we own from the player but keeps remembering them. */
    public void sweep() {
        stripOwned(playerData.getPlayer());
    }

    // ------------------------------------------------------------------
    // Join / leave
    // ------------------------------------------------------------------

    /**
     * Call when the player quits. Strips our modifiers off the live player (so nothing lingers on their saved data)
     * while remembering which ones were active so they come back on rejoin.
     */
    public void onLeave() {
        stripOwned(playerData.getPlayer());
    }

    /** Called from PlayerData#reInitPlayer once the new Player object is set: re-applies what should still be active. */
    @Override
    public void updatePlayer() {
        Player player = onlinePlayer();
        if (player == null) return;

        stripOwned(player); // drop anything stale first
        for (Entry entry : new ArrayList<>(modifiers.values())) {
            attach(entry);
        }
    }

    // ------------------------------------------------------------------
    // Internals
    // ------------------------------------------------------------------

    private void attach(Entry entry) {
        Player player = onlinePlayer();
        if (player == null) return; // applied on rejoin by updatePlayer()

        AttributeInstance instance = player.getAttribute(entry.attribute());
        if (instance == null) return;

        removeByKey(instance, entry.modifier().getKey()); // never stack a duplicate
        instance.addTransientModifier(entry.modifier());
    }

    private void detach(Entry entry) {
        Player player = playerData.getPlayer();
        if (player == null) return;

        AttributeInstance instance = player.getAttribute(entry.attribute());
        if (instance == null) return;
        removeByKey(instance, entry.modifier().getKey());
    }

    /** Removes every modifier whose key is ours (bingo4:pa_*) from every attribute of the player. */
    private void stripOwned(Player player) {
        if (player == null) return;
        for (Attribute attribute : Registry.ATTRIBUTE) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) continue;
            for (AttributeModifier modifier : new ArrayList<>(instance.getModifiers())) {
                if (isOwned(modifier.getKey())) instance.removeModifier(modifier);
            }
        }
    }

    private static void removeByKey(AttributeInstance instance, NamespacedKey key) {
        for (AttributeModifier modifier : new ArrayList<>(instance.getModifiers())) {
            if (modifier.getKey().equals(key)) instance.removeModifier(modifier);
        }
    }

    private static NamespacedKey keyFor(String id) {
        return new NamespacedKey(Bingo4.getInstance(), KEY_PREFIX + id);
    }

    private static boolean isOwned(NamespacedKey key) {
        return key.getNamespace().equals(NAMESPACE) && key.getKey().startsWith(KEY_PREFIX);
    }

    private Player onlinePlayer() {
        Player player = playerData.getPlayer();
        return (player != null && player.isOnline()) ? player : null;
    }
}