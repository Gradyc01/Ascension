package org.bingo4.Kits;

import org.bingo4.Items.Songs.Ability;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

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

    private static ItemStack createAbilitySlotItemStack(int abilityNumber) {
        ItemStack item = new ItemStack(Material.GRAY_DYE);
        ItemMeta meta = item.getItemMeta();
        meta.customName(TextUtil.makeText("Ability #" + abilityNumber, TextUtil.AQUA));
        item.setItemMeta(meta);
        return item;
    }
}
