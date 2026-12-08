package org.bingo4.listeners.Combat;

import io.papermc.paper.event.entity.EntityEquipmentChangedEvent;
import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.ItemComparison;
import org.bingo4.Utility.TextUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class onEquipmentChange implements Listener {
    private final Bingo4 plugin =  Bingo4.getInstance();

    @EventHandler
    public void onEquipmentChange(EntityEquipmentChangedEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
//        boolean checkForWeaponChange = false;
//        boolean checkForArmorChange = false;

        PlayerData pD = PlayerUtil.getPlayerData(player);
        if (pD == null) return; //TODO: Shitty solve caused by changing inv when player leaves
        for (Map.Entry<EquipmentSlot, EntityEquipmentChangedEvent.EquipmentChange> entry : new HashMap<>(event.getEquipmentChanges()).entrySet()) {
            EquipmentSlot slot = entry.getKey();
            EntityEquipmentChangedEvent.EquipmentChange change = entry.getValue();
            if (slot == EquipmentSlot.HAND || slot == EquipmentSlot.OFF_HAND &&
                    !ItemComparison.equalItems(change.newItem(), change.oldItem())) {

//                checkForWeaponChange = true;
            } else {
                // PlayerArmor decides if this was a sanctioned change, a break, or something to correct
                if (plugin.getGameState().inGame()) {
                    pD.getPlayerArmor().onEquipmentChange(slot, change.oldItem(), change.newItem());
                }
                if (!ItemComparison.equalItems(change.newItem(), change.oldItem())) {
//                checkForArmorChange = true;
                    checkForArmorChange(pD, change.oldItem(), change.newItem());
                }
            }
        }

//        if (checkForWeaponChange) checkForWeaponChange(pD);
//        if (checkForArmorChange) checkForArmorChange(pD);
    }

    /*Armor slots are managed by PlayerArmor, players can't change them by hand*/
    @EventHandler(ignoreCancelled = true)
    public void onArmorSlotClick(InventoryClickEvent event) {
        if (!plugin.getGameState().inGame()) return;
        if (event.getSlotType() == InventoryType.SlotType.ARMOR) {
            event.setCancelled(true);
        }
    }

    private void checkForWeaponChange(PlayerData playerData) {
//        playerData.getPlayer().sendMessage(TextUtil.makeText("Weapon has changed"));
    }

    private void checkForArmorChange(PlayerData playerData, ItemStack oldItem, ItemStack newItem) {
//        ArmorPiece oldPiece = plugin.getCraftData().findArmorPiece(oldItem);
//        ArmorPiece newPiece = plugin.getCraftData().findArmorPiece(newItem);
//        TextUtil.debugText(oldItem.getType() + "     "  + newItem.getType());
//        if (oldPiece != null) oldPiece.removeStatArmor(playerData.getPlayerArmorEffects());
//        if (newPiece != null) newPiece.addStatArmor(playerData.getPlayerArmorEffects());

    }
}