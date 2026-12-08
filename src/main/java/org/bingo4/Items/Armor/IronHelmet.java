package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class IronHelmet extends VanillaArmor {
    public IronHelmet() {
        super("Iron Helmet", "iron_helmet");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.IRON_HELMET);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(121);
        item.setItemMeta(meta);
        return item;
    }
}
