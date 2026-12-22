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

public class DefaultSword extends CustomItem implements ComebackEnchants {
    public DefaultSword() {
        this("Iron Sword", "default_sword");
    }

    protected DefaultSword(String displayName, String key) {
        super(displayName, key);
    }


    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.IRON_SWORD);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        CustomItemTags.apply(item, LOCKED_INVENTORY);
        return item;
    }


    @Override
    public List<Enchantment> getComebackEnchants() {
        return new ArrayList<>(List.of(Enchantment.SHARPNESS, Enchantment.SMITE));
    }
}
