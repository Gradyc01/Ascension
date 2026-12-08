package org.bingo4.Items.Armor;

import org.bingo4.Items.CustomItem;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class LeatherHelmet extends VanillaArmor {
    public LeatherHelmet() {
        super("Leather Helmet", "leather_helmet");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.LEATHER_HELMET);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        return item;
    }
}
