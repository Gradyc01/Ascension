package org.bingo4.Items.Uncraftable.Default;

import org.bingo4.Interfaces.ComebackEnchants;
import org.bingo4.Items.CustomItemTags;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import static org.bingo4.Items.CustomItemTags.LOCKED_INVENTORY;

public class AnarchistPickaxe extends DefaultSword implements ComebackEnchants {
    public AnarchistPickaxe() {
        super("Arcanist's Pickaxe", "arcanist_pickaxe");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.DIAMOND_PICKAXE);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        CustomItemTags.apply(item, LOCKED_INVENTORY);
        return item;
    }
}
