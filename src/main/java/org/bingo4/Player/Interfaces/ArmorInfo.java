package org.bingo4.Player.Interfaces;

import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

import static org.bingo4.Items.CustomItemTags.*;

/**
 * Long-lived record of one armor piece a player owns. The wardrobe stores these instead of ItemStacks:
 * the only things kept are the slot, material and the item's meta (enchants, durability, attributes...).
 * A physical ItemStack is only built when the piece is equipped, and it carries ARMOR_ID so any event can
 * be mapped back to its ArmorInfo.
 */
public class ArmorInfo {
    private final String armorUUID;
    private final EquipmentSlot slot;
    private final Material material;
    private ItemMeta itemMeta;

    public ArmorInfo(EquipmentSlot slot, ItemStack itemStack) {
        this.armorUUID = UUID.randomUUID().toString();
        this.slot = slot;
        ItemStack copy = itemStack.clone(); // never tag / mutate the caller's stack
        copy.setAmount(1);
        apply(copy, ARMOR_ID, armorUUID);
        this.material = copy.getType();
        this.itemMeta = copy.getItemMeta();
    }

    /** Refreshes the stored meta (durability) from the physical piece this info describes. */
    public void updateItemMeta(ItemStack item) {
        if (!getTagValue(item, ARMOR_ID).equals(armorUUID)) {
            throw new RuntimeException(String.format("Armor piece '%s''s UUID does not match with Armor Info's UUID", TextUtil.getItemNameString(item)));
        }
        itemMeta = item.getItemMeta();
    }

    /**
     * Builds the physical item for this piece. It is tagged SANCTION_ARMOR_CHANGE so the equipment listener
     * knows this change came from PlayerArmor.
     */
    public ItemStack buildItem() {
        ItemStack item = new ItemStack(material);
        item.setItemMeta(itemMeta.clone());
        apply(item, SANCTION_ARMOR_CHANGE);
        return item;
    }

    /** False once the piece has no durability left. */
    public boolean isUsable() {
        int max = material.getMaxDurability();
        return max <= 0 || !(itemMeta instanceof Damageable d) || d.getDamage() < max;
    }

    public int getEnchantLevel(Enchantment enchantment) {
        return itemMeta.getEnchantLevel(enchantment);
    }

    public String getArmorUUID() {
        return armorUUID;
    }

    public EquipmentSlot getSlot() {
        return slot;
    }

    public Material getMaterial() {
        return material;
    }
}