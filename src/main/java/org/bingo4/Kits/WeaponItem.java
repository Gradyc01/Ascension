package org.bingo4.Kits;

import org.bingo4.Interfaces.ComebackEnchants;
import org.bingo4.Items.CustomItem;
import org.bingo4.Items.ItemList;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static java.util.Collections.unmodifiableList;

public class WeaponItem extends KitItem {

    private final String weaponType;
    private final List<Enchantment> comebackEnchants;
    public WeaponItem(ItemList itemList, int defaultSlot, String weaponType, PlayerData playerData, List<Enchantment> comebackEnchants) {
        super(itemList, defaultSlot, playerData);
        this.comebackEnchants = unmodifiableList(comebackEnchants);
        this.weaponType = weaponType;
    }

    public WeaponItem(ItemList itemList, int defaultSlot, String weaponType, PlayerData playerData) {
        this(itemList, defaultSlot, weaponType, playerData, getComebackEnchantsFromItem(itemList.item()));
    }

    public String getWeaponType() {
        return weaponType;
    }

    public List<Enchantment> getComebackEnchants() {
        return comebackEnchants;
    }

    private static List<Enchantment> getComebackEnchantsFromItem(CustomItem customItem) {
        if (customItem instanceof ComebackEnchants comebackEnchants) {
            return comebackEnchants.getComebackEnchants();
        }
        return new ArrayList<>();
    }
}
