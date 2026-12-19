package org.bingo4.Kits.GUIs;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bingo4.Interfaces.AscensionGUI;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Kits.AbilityItem;
import org.bingo4.Kits.ArmorItem;
import org.bingo4.Kits.Kits.Kit;
import org.bingo4.Kits.KitItem;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.SoundUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.craftbukkit.inventory.CraftItemMetas;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.logging.Level.FINE;
import static java.util.logging.Level.SEVERE;
import static java.util.logging.Level.WARNING;

public class EditKitGUI extends AscensionGUI {
    private final Kit kit;
    private final PlayerData playerData;
    private final Set<ItemStack> immovableItems;
    private final Map<ItemStack, KitItem> kitItemMap;
    private final Set<Integer> indexSet;
    private final ItemStack confirmButton;
    private final ItemStack cancelButton;
    public EditKitGUI(PlayerData playerData, Kit kit) {
        super(playerData.getPlayer(), 6, TextUtil.makeText("Editing Layout: " + kit.getDisplayName()));
        this.kit = kit;
        this.playerData = playerData;
        immovableItems = new HashSet<>();
        immovableItems.add(setBackgroundItem(inventory, 4, 6, 9, 10, 11, 12, 13, 14, 15, 16, 17));
        indexSet = new HashSet<>(Set.of(8, 7));
        initializeArmorItems(indexSet);
        kitItemMap = initializeKitItems(indexSet);
        confirmButton = initSelectButton();
        inventory.setItem(8, confirmButton);
        cancelButton = initCancelButton();
        inventory.setItem(7, cancelButton);

        open(playerData.getPlayer());
    }

    private void initializeArmorItems(Set<Integer> indexSet) {
        for (ArmorItem armorItem : kit.getArmorItems()) {
            int slotNumber = getCorrespondingArmorSlotNumber(armorItem.getArmorSlot());
            if (!indexSet.add(slotNumber)) {
                TextUtil.debugText(String.format("Edit Kit GUI is broken as an initialized Armor Item is now being " +
                        "placed in the same slot %s", slotNumber), SEVERE);
            }
            inventory.setItem(slotNumber, armorItem.getItem());
            immovableItems.add(armorItem.getItem());
        }
    }

    private Map<ItemStack, KitItem> initializeKitItems(Set<Integer> indexSet) {
        Map<ItemStack, KitItem> map = new HashMap<>();
        List<KitItem> allkitItems = new ArrayList<>(kit.getKitItems());
        allkitItems.addAll(kit.getSelectedAbilities());
        for (KitItem kitItem : allkitItems) {
            int slotNumber = getCorrespondingInventorySlotNumber(kitItem.getSlot());
            if (!indexSet.add(slotNumber)) {
                TextUtil.debugText(String.format("Edit Kit GUI is broken initializing Kit Item '%s' " +
                        "placed in the same slot %s", kitItem.getItemKey(), slotNumber), WARNING);
                slotNumber = findFirstFreeSlot();
            }

            ItemStack item = kitItem.getItem();
            if (kitItem instanceof AbilityItem abilityItem) {
                item.setData(DataComponentTypes.CUSTOM_NAME, TextUtil.makeText(TextUtil.getItemNameString(item), TextUtil.GRAY)
                        .append(TextUtil.makeText(" " + abilityItem.getAbilityName(), TextUtil.AQUA)));
            }
            inventory.setItem(slotNumber, item);
            map.put(item, kitItem);
        }
        return map;
    }

    private void saveSlots() {
        for (int index = 0; index < 54; index++) {
            ItemStack item = inventory.getItem(index);
            KitItem kitItem = kitItemMap.get(item);
            if (kitItem != null) {
                TextUtil.debugText(String.format("[EditKitGUI '%s] Saving item '%s' on chest Index '%s' to inventory index '%s'",
                        playerData.getPlayer().getName(), TextUtil.getItemNameString(item),
                        index, getCorrespondingPlayerInventorySlotNumber(index))
                , FINE);
                kitItem.setSlot(getCorrespondingPlayerInventorySlotNumber(index));
            }
        }
    }

    private int findFirstFreeSlot() {
        for (int i = 18; i < 54; i++) {
            if (inventory.getItem(i) == null || inventory.getItem(i).getType().isAir()) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void interactWithGUIButtons(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        if (item != null && immovableItems.contains(item)) {
            event.setCancelled(true);
            return;
        }
        if (!(event.getAction().equals(InventoryAction.PICKUP_ALL)
                || event.getAction().equals(InventoryAction.PLACE_ALL)
                || event.getAction().equals(InventoryAction.SWAP_WITH_CURSOR))) {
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

            SoundUtil.playHighPitchPling(playerData.getPlayer());
            playerData.getPlayer().sendMessage(TextUtil.makeText("Saving layout: ", TextUtil.GREEN)
                    .append(TextUtil.makeText(kit.getDisplayName(), TextUtil.AQUA)));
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
            return 5;
        }
        throw new RuntimeException(String.format("[Edit Kits GUI] should not have a non inventory slot number Got '%s'", playerInventorySlot));
    }

    private static int getCorrespondingPlayerInventorySlotNumber(int chestInventorySlot) {
        if (chestInventorySlot >= 45 && chestInventorySlot < 54) {
            return chestInventorySlot - 45;
        } else if (chestInventorySlot >= 18 && chestInventorySlot < 45) {
            return chestInventorySlot - 9;
        } else if (chestInventorySlot == 5) {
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
