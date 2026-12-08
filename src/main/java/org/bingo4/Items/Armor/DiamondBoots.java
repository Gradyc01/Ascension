package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class DiamondBoots extends VanillaArmor {
    public DiamondBoots() {
        super("Diamond Boots", "diamond_boots");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.DIAMOND_BOOTS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(195);
        item.setItemMeta(meta);
        return item;
    }
}
