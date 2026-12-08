package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class GoldHelmet extends VanillaArmor {
    public GoldHelmet() {
        super("Gold Helmet", "golden_helmet");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.GOLDEN_HELMET);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(77);
        item.setItemMeta(meta);
        return item;
    }
}
