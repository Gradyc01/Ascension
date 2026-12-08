package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class DiamondHelmet extends VanillaArmor {
    public DiamondHelmet() {
        super("Diamond Helmet", "diamond_helmet");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.DIAMOND_HELMET);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(165);
        item.setItemMeta(meta);
        return item;
    }
}
