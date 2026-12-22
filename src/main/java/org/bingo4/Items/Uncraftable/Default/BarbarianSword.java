package org.bingo4.Items.Uncraftable.Default;

import org.bingo4.Interfaces.ComebackEnchants;
import org.bingo4.Items.CustomItem;
import org.bingo4.Items.CustomItemTags;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.ArrayList;
import java.util.List;

import static org.bingo4.Items.CustomItemTags.LOCKED_INVENTORY;

public class BarbarianSword extends DefaultSword implements ComebackEnchants {
    public BarbarianSword() {
        super("Netherite Sword", "barbarian_sword");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.NETHERITE_SWORD);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        CustomItemTags.apply(item, LOCKED_INVENTORY);
        return item;
    }
}
