package org.bingo4.Kits;

import org.bingo4.Items.ItemList;
import org.bingo4.Kits.GUIs.SlotRestriction;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.inventory.ItemStack;

import static org.bingo4.Kits.GUIs.SlotRestriction.ANY;

public class KitItem {

    private final ItemStack item;
    private final String itemKey;
    private int slot;
    private SlotRestriction slotRestriction;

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
        this.slotRestriction = ANY;
    }

    public ItemStack getItem() {
        return item.clone();
    }

    public String getItemKey() {
        return itemKey;
    }

    public SlotRestriction getSlotRestriction() {
        return slotRestriction;
    }

    public void setSlotRestriction(SlotRestriction slotRestriction) {
        this.slotRestriction = slotRestriction;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }
}


