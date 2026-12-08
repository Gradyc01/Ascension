package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class IronLeggings extends VanillaArmor {
    public IronLeggings() {
        super("Iron Leggings", "iron_leggings");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.IRON_LEGGINGS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(165);
        item.setItemMeta(meta);
        return item;
    }
}
