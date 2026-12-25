package org.bingo4.Items.Uncraftable.Default;

import org.bingo4.Interfaces.ComebackEnchants;
import org.bingo4.Items.CustomItem;
import org.bingo4.Items.CustomItemTags;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.List;

import static org.bingo4.Items.CustomItemTags.LOCKED_INVENTORY;
import static org.bukkit.enchantments.Enchantment.LOYALTY;

public class PoseidonTrident extends CustomItem implements ComebackEnchants {
    public PoseidonTrident() {
        super("Poseidon's Trident", "poseidon_trident");
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.TRIDENT);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.PINK));
        meta.setUnbreakable(true);
        meta.addEnchant(LOYALTY, 1, true);
        meta.setMaxStackSize(2);
        item.setItemMeta(meta);
        generateUniqueModelNumber(item);
        CustomItemTags.apply(item, LOCKED_INVENTORY);
        return item;
    }

    @Override
    public ItemStack getResult() {
        ItemStack item = super.getResult();
        item.setAmount(2);
        return item;
    }

    @Override
    public List<Enchantment> getComebackEnchants() {
        return List.of(LOYALTY);
    }
}
