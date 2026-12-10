package org.bingo4.Items;

import org.bingo4.Items.Armor.*;
import org.bingo4.Items.Craftable.Craft;

public enum ItemList {
    LEATHER_HELMET(new LeatherHelmet()),
    LEATHER_CHESTPLATE(new LeatherChestplate()),
    LEATHER_LEGGINGS(new LeatherLeggings()),
    LEATHER_BOOTS(new LeatherBoots()),
    COPPER_HELMET(new CopperHelmet()),
    COPPER_CHESTPLATE(new CopperChestplate()),
    COPPER_LEGGINGS(new CopperLeggings()),
    COPPER_BOOTS(new CopperBoots()),
    IRON_HELMET(new IronHelmet()),
    IRON_CHESTPLATE(new IronChestplate()),
    IRON_LEGGINGS(new IronLeggings()),
    IRON_BOOTS(new IronBoots()),
    GOLD_HELMET(new GoldHelmet()),
    GOLD_CHESTPLATE(new GoldChestplate()),
    GOLD_LEGGINGS(new GoldLeggings()),
    GOLD_BOOTS(new GoldBoots()),
    DIAMOND_HELMET(new DiamondHelmet()),
    DIAMOND_CHESTPLATE(new DiamondChestplate()),
    DIAMOND_LEGGINGS(new DiamondLeggings()),
    DIAMOND_BOOTS(new DiamondBoots()),
    STARTING_ELYTRA(new StartingElytra());


    private final CustomItem customItem;

    ItemList(CustomItem customItem) {
        this.customItem = customItem;
    }

    public CustomItem item() {
        return customItem;
    }

    public CustomItem craft() {
        if (customItem instanceof Craft craft) {
            return craft;
        }
        throw new RuntimeException(String.format("%s is not a craft", customItem.getDisplayName()));
    }

}
