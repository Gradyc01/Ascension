package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class GoldChestplate extends VanillaArmor {
    public GoldChestplate() {
        super("Gold Chestplate", "golden_chestplate");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.GOLDEN_CHESTPLATE);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(112);
        item.setItemMeta(meta);
        return item;
    }
}
