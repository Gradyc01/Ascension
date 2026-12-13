package org.bingo4.Kits;

import org.bingo4.Items.ItemList;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.inventory.ItemStack;

public class WeaponItem extends KitItem {

    private final String weaponType;
    public WeaponItem(ItemList itemList, int defaultSlot, String weaponType, PlayerData playerData) {
        super(itemList, defaultSlot, playerData);
        this.weaponType = weaponType;
    }

    public String getWeaponType() {
        return weaponType;
    }
}
