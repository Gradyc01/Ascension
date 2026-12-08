package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class LeatherBoots extends VanillaArmor {
    public LeatherBoots() {
        super("Leather Boots", "leather_boots");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.LEATHER_BOOTS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        return item;
    }
}
