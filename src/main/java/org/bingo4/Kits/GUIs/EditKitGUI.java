package org.bingo4.Kits.GUIs;

import org.bingo4.Interfaces.AscensionGUI;
import org.bingo4.Kits.ArmorItem;
import org.bingo4.Kits.Heroes.Kit;
import org.bingo4.Kits.KitItem;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EditKitGUI extends AscensionGUI {
    private final Kit kit;
    private final PlayerData playerData;
    private final Set<ItemStack> immovableItems;
    private final Map<ItemStack, KitItem> kitItemMap;
    private final ItemStack confirmButton;
    private final ItemStack cancelButton;
    public EditKitGUI(PlayerData playerData, Kit kit) {
        super(playerData.getPlayer(), 6, TextUtil.makeText("Editing: " + kit.getDisplayName()));
        this.kit = kit;
        this.playerData = playerData;
        immovableItems = new HashSet<>();
        immovableItems.add(setBackgroundItem(inventory, 4, 6, 9, 10, 11, 12, 13, 14, 15, 16, 17));
        initializeArmorItems();
        kitItemMap = initializeKitItems();
        confirmButton = initSelectButton();
        inventory.setItem(8, confirmButton);
        cancelButton = initCancelButton();
        inventory.setItem(7, cancelButton);
    }

    private void initializeArmorItems() {
        for (ArmorItem armorItem : kit.getArmorItems()) {
            inventory.setItem(getCorrespondingArmorSlotNumber(armorItem.getArmorSlot()), armorItem.getItem());
            immovableItems.add(armorItem.getItem());
        }
    }

    private Map<ItemStack, KitItem> initializeKitItems() {
        Map<ItemStack, KitItem> map = new HashMap<>();
        for (KitItem kitItem : kit.getKitItems()) {
            inventory.setItem(getCorrespondingInventorySlotNumber(kitItem.getSlot()), kitItem.getItem());
            map.put(kitItem.getItem(), kitItem);
        }
        return map;
    }

    private void saveSlots() {
        for (int index = 0; index < 54; index++) {
            ItemStack item = inventory.getItem(index);
            KitItem kitItem = kitItemMap.get(item);
            if (kitItem != null) {
                kitItem.setSlot(getCorrespondingPlayerInventorySlotNumber(index));
            }
        }
    }

    @Override
    public void interactWithGUIButtons(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        TextUtil.debugText(event.getAction().name());
        if (item != null && immovableItems.contains(item)) {
            event.setCancelled(true);
            return;
        }
        if (!(event.getAction().equals(InventoryAction.PICKUP_ALL) || event.getAction().equals(InventoryAction.PLACE_ALL))) {
            event.setCancelled(true);
            return;
        }

        if (event.getClickedInventory() == null || event.getClickedInventory() instanceof PlayerInventory) {
            event.setCancelled(true);
            return;
        }

        if (item != null && item.equals(confirmButton) && event.getCursor().getType().isAir()) {
            event.setCancelled(true);
            saveSlots();
            new KitGUI(playerData, kit);
        } else if (item != null && item.equals(cancelButton) && event.getCursor().getType().isAir()) {
            event.setCancelled(true);
            new KitGUI(playerData, kit);
        }
    }

    @Override
    public boolean runWhenCloseGUI(InventoryCloseEvent event) {
        ItemStack item = playerData.getPlayer().getItemOnCursor();
        if (!item.getType().isAir()) {
            item.setAmount(0);
        }
        return true;
    }

    @Override
    public boolean runWhenDragGUI(InventoryDragEvent event) {
        event.setCancelled(true);
        return true;
    }

    private static int getCorrespondingArmorSlotNumber(EquipmentSlot equipmentSlot) {
        return switch (equipmentSlot) {
            case HEAD -> 0;
            case CHEST -> 1;
            case LEGS -> 2;
            case FEET -> 3;
            default -> throw new RuntimeException(String.format("[Edit Kits GUI] should not have a non armor equipment slot. Got '%s'", equipmentSlot));
        };
    }

    private static int getCorrespondingInventorySlotNumber(int playerInventorySlot) {
        if (playerInventorySlot >= 0 && playerInventorySlot < 9) {
            return playerInventorySlot + 45;
        } else if (playerInventorySlot >= 9 && playerInventorySlot < 36) {
            return playerInventorySlot + 9;
        } else if (playerInventorySlot == 40) {
            return 6;
        }
        throw new RuntimeException(String.format("[Edit Kits GUI] should not have a non inventory slot number Got '%s'", playerInventorySlot));
    }

    private static int getCorrespondingPlayerInventorySlotNumber(int chestInventorySlot) {
        if (chestInventorySlot >= 45 && chestInventorySlot < 54) {
            return chestInventorySlot - 45;
        } else if (chestInventorySlot >= 18 && chestInventorySlot < 45) {
            return chestInventorySlot - 9;
        } else if (chestInventorySlot == 6) {
            return 40;
        }
        throw new RuntimeException(String.format("[Edit Kits GUI] should not have a non player inventory slot number Got '%s'", chestInventorySlot));
    }

    private ItemStack initSelectButton() {
        return initExplainerItem(Material.GREEN_TERRACOTTA, List.of(), TextUtil.makeText("Select", TextUtil.GREEN));
    }

    private ItemStack initCancelButton() {
        return initExplainerItem(Material.RED_TERRACOTTA, List.of(), TextUtil.makeText("Cancel", TextUtil.RED));
    }
}
