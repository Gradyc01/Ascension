package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class GoldLeggings extends VanillaArmor {
    public GoldLeggings() {
        super("Gold Leggings", "golden_leggings");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.GOLDEN_LEGGINGS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(105);
        item.setItemMeta(meta);
        return item;
    }
}
