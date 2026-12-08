package org.bingo4.Items.Armor;

import org.bingo4.Items.CustomItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class LeatherChestplate extends VanillaArmor {
    public LeatherChestplate() {
        super("Leather Chestplate", "leather_chestplate");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.LEATHER_CHESTPLATE);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        return item;
    }
}
