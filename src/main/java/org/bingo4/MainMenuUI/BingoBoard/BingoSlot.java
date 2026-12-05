package org.bingo4.MainMenuUI.BingoBoard;

import org.bingo4.Items.ItemLists.BingoItem;
import org.bingo4.Items.UnlockRecommender;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class BingoSlot {
    private BingoItem item;
    private PlayerData claimer;
    private boolean locked;

    public BingoSlot(BingoItem item) {
        this.item = item;
        this.claimer = null;
        locked = false;
        UnlockRecommender.getInstance().addRecipes(item.getItem());
    }
    
    public ItemStack getItem() {
        return item.getItem();
    }

    public ItemStack getDisplayItem() {
        ItemStack item = getItem();
        ItemMeta meta = item.getItemMeta();
        meta.lore(this.item.getDescription());
        item.setItemMeta(meta);
        return item;
    }

    public PlayerData getClaimer() {
        return claimer;
    }

    public void setClaimer(PlayerData claimer) {
        this.claimer = claimer;
    }

    public void setItem(BingoItem item) {
        UnlockRecommender.getInstance().removeRecipes(this.item.getItem());
        this.item = item;
        UnlockRecommender.getInstance().addRecipes(this.item.getItem());
    }

    public void setLocked() {
        locked = true;
        this.item = new BingoItem(new ItemStack(Material.BEDROCK));
    }

    public boolean isClaimed() {
        return claimer != null;
    }

    public boolean isLocked() {
        return locked;
    }
}
