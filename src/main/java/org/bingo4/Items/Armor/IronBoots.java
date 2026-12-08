package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class IronBoots extends VanillaArmor {
    public IronBoots() {
        super("Iron Boots", "iron_boots");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.IRON_BOOTS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(143);
        item.setItemMeta(meta);
        return item;
    }
}
