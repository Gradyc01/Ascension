package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class CopperBoots extends VanillaArmor {
    public CopperBoots() {
        super("Copper Boots", "copper_boots");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.COPPER_BOOTS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(65);
        item.setItemMeta(meta);
        return item;
    }
}
