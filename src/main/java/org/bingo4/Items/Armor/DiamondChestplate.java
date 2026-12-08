package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class DiamondChestplate extends VanillaArmor {
    public DiamondChestplate() {
        super("Diamond Chestplate", "diamond_chestplate");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.DIAMOND_CHESTPLATE);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(240);
        item.setItemMeta(meta);
        return item;
    }
}
