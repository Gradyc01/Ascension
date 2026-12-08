package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class CopperChestplate extends VanillaArmor {
    public CopperChestplate() {
        super("Copper Chestplate", "copper_chestplate");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.COPPER_CHESTPLATE);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(80);
        item.setItemMeta(meta);
        return item;
    }
}
