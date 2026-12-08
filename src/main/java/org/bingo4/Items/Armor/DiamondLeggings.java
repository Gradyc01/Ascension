package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class DiamondLeggings extends VanillaArmor {
    public DiamondLeggings() {
        super("Diamond Leggings", "diamond_leggings");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.DIAMOND_LEGGINGS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(225);
        item.setItemMeta(meta);
        return item;
    }
}
