package org.bingo4.Items.Armor;

import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public class StartingElytra extends VanillaArmor {
    public StartingElytra() {
        super("Starting Elytra", "elytra", false);
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.ELYTRA);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setUnbreakable(true);
        meta.setEnchantmentGlintOverride(true);
        meta.displayName(TextUtil.makeText(getDisplayName()));
        generateUniqueModelNumber(item);
        item.setItemMeta(meta);
        return item;
    }
}
