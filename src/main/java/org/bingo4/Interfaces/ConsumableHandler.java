package org.bingo4.Interfaces;

import org.bingo4.Player.Data.PlayerData;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import static org.bingo4.Utility.ItemComparison.itemParser;


public interface ConsumableHandler {
    HashMap<String, Set<ConsumableHandler>> items = new HashMap<>();
    /* Gets the item in the ConsumableHandler*/
    ItemStack getItem();
    /* What happens when it is clicked
    Returns True if successful
    False Otherwise*/
    boolean uponEat(PlayerItemConsumeEvent event, ItemStack item, PlayerData pD);
    /* Registers item into Items*/
    void registerItem();

    default void addItem(ItemStack item, ConsumableHandler itemClick) {
        String parsed = itemParser(item);
        Set<ConsumableHandler> itemClicks = items.getOrDefault(parsed, new HashSet<>());
        itemClicks.add(itemClick);
        items.put(parsed, itemClicks);
    }

    static Set<ConsumableHandler> findConsumable(ItemStack item) {
        if (item == null) return null;
        return items.get(itemParser(item));
    }

    /* Compares item1 and item2 if they are the same return True
    False Otherwise */
    static boolean compareItems(ItemStack item1, ItemStack item2) {
        return itemParser(item1).equals(itemParser(item2));
    }
}
