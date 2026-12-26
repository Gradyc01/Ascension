package org.bingo4.listeners;


import org.bingo4.Bingo4;
import org.bingo4.Interfaces.AscensionGUI;
import org.bingo4.Interfaces.AscensionMenuGUI;
import org.bingo4.Interfaces.ItemApply;
import org.bingo4.Items.UnlockRecommender;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerInventoryTracker;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.SoundUtil;
import org.bingo4.Utility.TextUtil;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;


public class InventoryListener implements Listener {
    public InventoryListener() {


    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        Player player = (Player) e.getWhoClicked();
        PlayerData playerData = PlayerUtil.getPlayerData(player);
        if (playerData == null) return;
        Inventory inventory = e.getInventory();
        Pair<Inventory, AscensionGUI> playerGUI = Bingo4.getInstance().findInventory(player);
        if (playerGUI == null) {
            ItemApply itemApply = ItemApply.findDropItem(e.getCursor());
            if (itemApply != null && e.getCurrentItem() !=null && e.getCurrentItem().getType() != Material.AIR) {
                itemApply.uponApply(e, e.getCurrentItem(), e.getCursor(), PlayerUtil.getPlayerData(player));
            }
        }
        if (playerGUI == null && e.getCurrentItem() != null
                && e.getCurrentItem().getType() != Material.AIR && e.getInventory().getType() == InventoryType.CHEST) {
            PlayerInventoryTracker tracker = playerData.getPlayerInventoryTracker();
            tracker.needsUpdate();
            if (playerData.getPlayerArmor().addArmorPiece(e.getCurrentItem())) {
                e.getCurrentItem().setAmount(Math.max(0, e.getCurrentItem().getAmount() - 1));
                SoundUtil.playHighPitchPling(player);
            }
        }
        if (playerGUI != null && inventory == playerGUI.getLeft()) {
            if (playerGUI.getRight() instanceof AscensionMenuGUI && e.getCurrentItem() == null) return;
            playerGUI.getRight().interactWithGUIButtons(e);
            if (playerGUI.getRight() instanceof AscensionMenuGUI) e.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        Bingo4 plugin = Bingo4.getInstance();
        Player player = (Player) e.getPlayer();
        PlayerData playerData = PlayerUtil.getPlayerData(player);
        if (playerData == null) return;
        if (plugin.getGameState().inGame()) {
            PlayerInventoryTracker tracker = playerData.getPlayerInventoryTracker();
            if (tracker.isNeedsUpdate()) {
                TextUtil.debugText("Reparsing inventory " + player.getName());
                tracker.reparseInventory();
            }
        };
        Pair<Inventory, AscensionGUI> gui = plugin.findInventory(player);
        if (gui == null || gui.getRight().runWhenCloseGUI(e)) {
            plugin.removeGUI((Player) e.getPlayer());
        }
    }

    @EventHandler
    public void onItemPickup(EntityPickupItemEvent e) {
        if (!Bingo4.getInstance().getGameState().inGame()) return;
        if (!(e.getEntity() instanceof Player player)) return;
        PlayerData playerData = PlayerUtil.getPlayerData(player);
        if (playerData == null) return;
        ItemStack picked = e.getItem().getItemStack();
        // Armor never enters the inventory: it goes straight into the wardrobe and is equipped if it's the best
        if (playerData.getPlayerArmor().addArmorPiece(picked)) {
            e.setCancelled(true);
            e.getItem().remove();
            player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.5f, 2);
            UnlockRecommender.getInstance().checkMaterial(picked, player);
            return;
        }
        playerData.getPlayerInventoryTracker().addItems(picked);
        UnlockRecommender.getInstance().checkMaterial(picked, player);
    }

    @EventHandler
    public void onPlayerDropItemEvent(PlayerDropItemEvent e) {
        if (!Bingo4.getInstance().getGameState().inGame()) return;
        PlayerData playerData = PlayerUtil.getPlayerData(e.getPlayer());
        if (playerData == null) return;
        playerData.getPlayerInventoryTracker().removeItems(e.getItemDrop().getItemStack());
    }

    @EventHandler
    public void onPlayerDragEvent(InventoryDragEvent e) {
        Bingo4 plugin = Bingo4.getInstance();
        Player player = (Player) e.getWhoClicked();
        Pair<Inventory, AscensionGUI> gui = plugin.findInventory(player);
        if (gui == null) return;
        gui.getRight().runWhenDragGUI(e);
    }
}