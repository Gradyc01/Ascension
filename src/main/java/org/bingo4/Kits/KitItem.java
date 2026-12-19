package org.bingo4.Kits;

import org.bingo4.Items.ItemList;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.inventory.ItemStack;

public class KitItem {

    private final ItemStack item;
    private final String itemKey;
    private int slot;

    public KitItem(ItemList itemList, int defaultSlot, PlayerData playerData) {
        this(itemList.item().getKey(), itemList.item().getResult(playerData), defaultSlot, playerData);
    }

    public KitItem(String key, ItemStack itemStack, int defaultSlot, PlayerData playerData) {
        this(key, itemStack, defaultSlot);
    }

    public KitItem(ItemList itemList, int slot) {
       this(itemList.item().getKey(), itemList.item().getResult(), slot);
    }

    public KitItem(String key, ItemStack itemStack, int slot) {
        this.item = itemStack;
        this.itemKey = key;
        this.slot = slot;
    }

    public ItemStack getItem() {
        return item.clone();
    }

    public String getItemKey() {
        return itemKey;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }
}


