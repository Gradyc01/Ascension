package org.bingo4.Items.Uncraftable.Default;

import org.bingo4.Interfaces.ComebackEnchants;
import org.bingo4.Items.CustomItemTags;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.ArrayList;
import java.util.List;

import static org.bingo4.Items.CustomItemTags.LOCKED_INVENTORY;

public class AnarchistMace extends DefaultSword implements ComebackEnchants {
    public AnarchistMace() {
        super("Mace", "anarchist_mace");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.MACE);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        meta.addEnchant(Enchantment.WIND_BURST, 1, true);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        CustomItemTags.apply(item, LOCKED_INVENTORY);
        return item;
    }

    @Override
    public List<Enchantment> getComebackEnchants() {
        return new ArrayList<>(List.of(
                Enchantment.DENSITY,
                Enchantment.SMITE,
                Enchantment.WIND_BURST
        ));
    }
}
