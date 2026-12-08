package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class CopperLeggings extends VanillaArmor {
    public CopperLeggings() {
        super("Copper Leggings", "copper_leggings");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.COPPER_LEGGINGS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(75);
        item.setItemMeta(meta);
        return item;
    }
}
