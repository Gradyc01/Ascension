package org.bingo4.Items.Craftable.Vanilla;


import org.bingo4.Items.Craftable.Craft;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.Damageable;


public class Shield extends Craft implements Vanilla {
    public Shield() {
        super("Shield", "shield");
        result = initResult();
        recipe = initRecipe();
    }

    @Override
    protected Recipe initRecipe() {
        NamespacedKey key = NamespacedKey.minecraft(KEY);

        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.shape("ABA", "AAA", " A ");
        RecipeChoice.MaterialChoice planks = new RecipeChoice.MaterialChoice(Tag.PLANKS);
        recipe.setIngredient('A', planks);
        recipe.setIngredient('B', Material.IRON_INGOT);
        plugin.getServer().addRecipe(recipe);
        return recipe;
    }

    @Override
    protected ItemStack initResult() {
        ItemStack item = new ItemStack(Material.SHIELD);
        Damageable meta = (Damageable) item.getItemMeta();
        meta.setMaxDamage(256);
        item.setItemMeta(meta);
        return item;
    }
}
