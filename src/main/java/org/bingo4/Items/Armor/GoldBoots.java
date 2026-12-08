package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class GoldBoots extends VanillaArmor {
    public GoldBoots() {
        super("Gold Boots", "golden_boots");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.GOLDEN_BOOTS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(91);
        item.setItemMeta(meta);
        return item;
    }
}
