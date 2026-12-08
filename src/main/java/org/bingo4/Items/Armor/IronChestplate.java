package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class IronChestplate extends VanillaArmor {
    public IronChestplate() {
        super("Iron Chestplate", "iron_chestplate");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.IRON_CHESTPLATE);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(176);
        item.setItemMeta(meta);
        return item;
    }
}
