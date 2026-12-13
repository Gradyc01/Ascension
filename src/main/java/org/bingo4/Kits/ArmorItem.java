package org.bingo4.Kits;

import org.bingo4.Items.ItemList;
import org.bingo4.Utility.TextUtil;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public class ArmorItem extends KitItem {
    private final EquipmentSlot armorSlot;

    public ArmorItem(ItemList itemList, EquipmentSlot armorSlot) {
        super(itemList, -1);
        if (!armorSlot.isArmor()) {
            throw new RuntimeException(String.format("Equipment slot for Armor Item '%s' must be a armor equipment slot was instead '%s'",
                    TextUtil.getItemNameString(itemList.item().getResult()), armorSlot));
        }
        this.armorSlot = armorSlot;
    }

    public EquipmentSlot getArmorSlot() {
        return armorSlot;
    }
}
