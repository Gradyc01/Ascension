package org.bingo4.Items;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.UseCooldown;
import org.bingo4.Bingo4;
import net.kyori.adventure.key.Key;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

import java.util.ArrayList;
import java.util.List;

public abstract class CustomItem {
    protected final String DISPLAY_NAME;
    protected final String KEY;
    protected ItemStack result;
    public CustomItem(String displayName, String key) {
        this(displayName, key, false, false);
    }

    public CustomItem(String displayName, String key, boolean dontGenerateResult, boolean removeVanillaRecipe) {
        this.DISPLAY_NAME = displayName;
        this.KEY = key;
        if (!dontGenerateResult) {
            result = initResult();
        }
        if (removeVanillaRecipe) {
            removeVanillaRecipe();
        }
    }

    public CustomItem(String displayName, String key, boolean dontGenerateResult) {
        this(displayName, key, dontGenerateResult, false);
    }

    /*Initialize the Custom Item Result and Returns the ItemStack*/
    protected abstract ItemStack initResult();

//    protected CustomModelDataComponent generateUniqueModelNumber(CustomModelDataComponent model) {
//        model.setFloats(new ArrayList<>(List.of((float) Bingo4.getInstance().generateModelNumber())));
//        return model;
//    }

    protected void addCooldownGroup(ItemStack item, float seconds) {
        item.setData(DataComponentTypes.USE_COOLDOWN,
                UseCooldown.useCooldown(seconds)
                        .cooldownGroup(Key.key(Bingo4.getInstance().getName().toLowerCase()+ ":" + getKey())));
    }

    protected Key getCooldownGroup(ItemStack item) {
        UseCooldown cooldown = item.getData(DataComponentTypes.USE_COOLDOWN);
        return cooldown != null ? cooldown.cooldownGroup() : null;
    }

    protected void addCooldownGroup(ItemStack item) {
        addCooldownGroup(item, 0.01f);
    }

    /*Generates a unique model number for ItemStack item*/
    protected void generateUniqueModelNumber(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        CustomModelDataComponent component = meta.getCustomModelDataComponent();
        component.setFloats(new ArrayList<>(List.of((float) Bingo4.getInstance().generateModelNumber())));
        meta.setCustomModelDataComponent(component);
        item.setItemMeta(meta);
    }

    /*Sets a model number for ItemStack item*/
    protected void setModelNumber(ItemStack item, int modelNumber) {
        ItemMeta meta = item.getItemMeta();
        CustomModelDataComponent component = meta.getCustomModelDataComponent();
        component.setFloats(new ArrayList<>(List.of((float) modelNumber)));
        meta.setCustomModelDataComponent(component);
        item.setItemMeta(meta);
    }

    protected void removeVanillaRecipe() {
        Bingo4.getInstance().getServer().removeRecipe(NamespacedKey.minecraft(KEY));
    }

    public String getDisplayName() {
        return DISPLAY_NAME;
    }

    public String getKey() {
        return KEY;
    }

    public ItemStack getResult() {
        return result.clone();
    }

    public ItemStack getResult(int amount) {
        ItemStack item = result.clone();
        item.setAmount(amount);
        return item;
    }

    public ItemStack getResult(PlayerData playerData) {
        return getResult();
    }
}
