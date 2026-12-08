package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class LeatherLeggings extends VanillaArmor {
    public LeatherLeggings() {
        super("Leather Leggings", "leather_leggings");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.LEATHER_LEGGINGS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        return item;
    }
}
