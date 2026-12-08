package org.bingo4.Items;

import org.bingo4.Bingo4;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The three kinds of item behaviour. Each constant owns a NamespacedKey that is
 * written to the item's PersistentDataContainer.
 *
 * An item with NO tag behaves exactly like GLOBAL, so GLOBAL mostly exists so you
 * can mark things explicitly.
 *
 * Usage:  ItemLock.apply(menuItem, ItemLock.LOCKED_SLOT);
 */
public enum CustomItemTags {

    /** Cannot be touched at all: no moving, splitting, dropping, swapping, stack changes. */
    LOCKED_SLOT("locked_slot", PersistentDataType.BOOLEAN),

    /** Can be rearranged inside the player's own inventory, but can never leave it. */
    LOCKED_INVENTORY("locked_inventory", PersistentDataType.BOOLEAN),

    ARMOR_ID("armor_id", PersistentDataType.STRING),
    SANCTION_ARMOR_CHANGE("armor_change", PersistentDataType.BOOLEAN),

    /** No restrictions. */
    GLOBAL("global", PersistentDataType.BOOLEAN);



    private final NamespacedKey key;
    private final PersistentDataType dataType;

    CustomItemTags(String id, PersistentDataType dataType) {
        this.key = new NamespacedKey(Bingo4.getInstance(), id);
        this.dataType = dataType;
    }

    public NamespacedKey getKey() {
        return key;
    }

    /** True for the armor system tags. They are independent of the lock group and live beside it on an item. */
    public boolean isArmorTag() {
        return this == ARMOR_ID || this == SANCTION_ARMOR_CHANGE;
    }

    /** Removes the tags that {@code type} replaces: an armor tag only replaces itself, a lock tag replaces the lock group. */
    private static void clearReplaced(PersistentDataContainer pdc, CustomItemTags type) {
        if (type.isArmorTag()) {
            pdc.remove(type.key);
            return;
        }
        for (CustomItemTags tag : values()) {
            if (!tag.isArmorTag()) pdc.remove(tag.key);
        }
    }

    /** True for every type that restricts movement in some way. */
    public boolean isRestricted() {
        return this == LOCKED_SLOT || this == LOCKED_INVENTORY;
    }

    /** Tags the item (replacing any previous lock type) and returns the same stack for chaining. */
    public static @NotNull ItemStack apply(@NotNull ItemStack item, @NotNull CustomItemTags type) {
        if (type.dataType != PersistentDataType.BOOLEAN) {
            throw new RuntimeException(String.format("Custom Item Tag: %s is suppose to only be booleans", type.key.asString()));
        }
        item.editMeta(meta -> {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            clearReplaced(pdc, type);
            pdc.set(type.key, PersistentDataType.BOOLEAN, true);
        });
        return item;
    }

    /** Tags the item (replacing any previous lock type) and returns the same stack for chaining. */
    public static @NotNull ItemStack apply(@NotNull ItemStack item, @NotNull CustomItemTags type, String value) {
        if (type.dataType != PersistentDataType.STRING) {
            throw new RuntimeException(String.format("Custom Item Tag: %s is suppose to only be string", type.key.asString()));
        }
        item.editMeta(meta -> {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            clearReplaced(pdc, type);
            pdc.set(type.key, PersistentDataType.STRING, value);
        });
        return item;
    }

    /** Removes any lock tag from the item. */
    public static @NotNull ItemStack clear(@NotNull ItemStack item) {
        item.editMeta(meta -> {
            for (CustomItemTags lock : values()) {
                if (!lock.isArmorTag()) meta.getPersistentDataContainer().remove(lock.key);
            }
        });
        return item;
    }

    /** Returns the item's lock type, or null if it has none (or is null/air). */
    public static boolean hasTags(@Nullable ItemStack item, CustomItemTags... tags) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        // values() order = strictest first, in case an item somehow has several tags
        for (CustomItemTags lock : tags) {
            if (!pdc.has(lock.key)) {
                return false;
            }
        }
        return true;
    }

    /** Returns the item's lock type, or null if it has none (or is null/air). */
    public static boolean hasTag(@Nullable ItemStack item, CustomItemTags... tags) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        // values() order = strictest first, in case an item somehow has several tags
        for (CustomItemTags lock : tags) {
            if (pdc.has(lock.key)) {
                return true;
            }
        }
        return false;
    }

    /** Returns the item's lock type, or null if it has none (or is null/air). */
    public static String getTagValue(@Nullable ItemStack item, CustomItemTags tag) {
        if (tag.dataType != PersistentDataType.STRING) {
            throw new RuntimeException(String.format("Custom Item Tag: %s is suppose to only be string", tag.key.asString()));
        }
        if (hasTags(item, tag)) {
            ItemMeta meta = item.getItemMeta();
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            return pdc.get(tag.key, PersistentDataType.STRING);
        } else {
            return "";
        }
    }
}