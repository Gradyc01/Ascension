package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class CopperHelmet extends VanillaArmor {
    public CopperHelmet() {
        super("Copper Helmet", "copper_helmet");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.COPPER_HELMET);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(55);
        item.setItemMeta(meta);
        return item;
    }
}
