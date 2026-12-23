package org.bingo4.Items.Armor;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class ChainLeggings extends VanillaArmor {
    public ChainLeggings() {
        super("Chainmail Leggings", "chainmail_leggings");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.CHAINMAIL_LEGGINGS);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(105);
        item.setItemMeta(meta);
        return item;
    }
}
