package org.bingo4.Kits;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.text.Component;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Items.Songs.Active;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class AbilityItem extends KitItem {
    private Ability ability;
    private final int abilityNumber;

    public AbilityItem(int abilityNumber, Ability ability, int defaultSlot) {
        super(abilityNumber + "", createAbilitySlotItemStack(abilityNumber), defaultSlot);
        this.abilityNumber = abilityNumber;
        this.ability = ability;
    }

    public Ability getAbility() {
        return ability;
    }

    public int getAbilityNumber() {
        return abilityNumber;
    }

    public void setAbility(Ability ability) {
        this.ability = ability;
    }

    public ItemStack getAbilityItem() {
        return ability.getResult();
    }

    public ItemStack getAbilityItem(boolean addStoryLore, boolean addUsageLore, boolean addChargeLore) {
        ItemStack item = ability.getResult();
        List<Component> lore = new ArrayList<>();
        if (addStoryLore) lore.addAll(ability.getStoryLore());
        if (addUsageLore) {
            lore.add(TextUtil.makeText(""));
            lore.addAll(ability.getUsageLore());
        }
        if (addChargeLore) {
            lore.add(TextUtil.makeText(""));
            lore.addAll(ability.getChargingLore());
        }
        String abilityType = ability instanceof Active ? "Active" : "Passive";
        item.setData(DataComponentTypes.CUSTOM_NAME, TextUtil.makeText(TextUtil.getItemNameString(item), TextUtil.AQUA)
                .append(TextUtil.makeText(" - "))
                .append(TextUtil.makeText(abilityType, TextUtil.GOLD)));
        item.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
        return item;
    }

    public String getAbilityName() {
        return ability.getDisplayName();
    }

    private static ItemStack createAbilitySlotItemStack(int abilityNumber) {
        ItemStack item = new ItemStack(Material.GRAY_DYE);
        ItemMeta meta = item.getItemMeta();
        meta.customName(TextUtil.makeText("Ability #" + abilityNumber, TextUtil.AQUA));
        item.setItemMeta(meta);
        return item;
    }
}
