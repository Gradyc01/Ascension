package org.bingo4.Kits.GUIs;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.text.Component;
import org.bingo4.Interfaces.AscensionGUI;
import org.bingo4.Items.Songs.Active;
import org.bingo4.Kits.AbilityItem;
import org.bingo4.Kits.ArmorItem;
import org.bingo4.Kits.Kits.Kit;
import org.bingo4.Kits.KitItem;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.SoundUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static java.util.logging.Level.FINE;
import static java.util.logging.Level.SEVERE;
import static java.util.logging.Level.WARNING;
import static org.bingo4.Kits.GUIs.SlotRestriction.HOTBAR;

public class EditKitGUI extends AscensionGUI {
    private static final NamespacedKey ID_KEY = new NamespacedKey("bingo4", "edit_kit_item_id");
    private static final NamespacedKey RESTRICTION_KEY = new NamespacedKey("bingo4", "slot_restriction");

    private static final int OFFHAND_SLOT = 5;
    private static final int CANCEL_SLOT = 7;
    private static final int CONFIRM_SLOT = 8;

    private final Kit kit;
    private final PlayerData playerData;
    /** A kit item's position in this list is the ID stored on its ItemStack. */
    private final List<KitItem> editableItems = new ArrayList<>();
    private boolean allowClose = false;

    public EditKitGUI(PlayerData playerData, Kit kit) {
        super(playerData.getPlayer(), 6, TextUtil.makeText("Editing Layout: " + kit.getDisplayName()));
        this.kit = kit;
        this.playerData = playerData;
        setBackgroundItem(inventory, 4, 6, 9, 10, 11, 12, 13, 14, 15, 16, 17);

        Set<Integer> indexSet = new HashSet<>(Set.of(CONFIRM_SLOT, CANCEL_SLOT));
        initializeArmorItems(indexSet);
        initializeKitItems(indexSet);
        inventory.setItem(CONFIRM_SLOT, initSelectButton());
        inventory.setItem(CANCEL_SLOT, initCancelButton());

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
        }
    }

    private void initializeKitItems(Set<Integer> indexSet) {
        List<KitItem> allKitItems = new ArrayList<>(kit.getKitItems());
        allKitItems.addAll(kit.getSelectedAbilities());

        for (KitItem kitItem : allKitItems) {
            int slotNumber = getCorrespondingInventorySlotNumber(kitItem.getSlot());
            if (!indexSet.add(slotNumber)) {
                TextUtil.debugText(String.format("Edit Kit GUI is broken initializing Kit Item '%s' " +
                        "placed in the same slot %s", kitItem.getItemKey(), slotNumber), WARNING);
                slotNumber = findFirstFreeSlot();
                indexSet.add(slotNumber);
            }

            // Clone so the GUI-only tags and name never touch the real kit item
            ItemStack item = kitItem.getItem().clone();
            if (kitItem instanceof AbilityItem abilityItem) {
                item.setData(DataComponentTypes.CUSTOM_NAME, TextUtil.makeText(TextUtil.getItemNameString(item), TextUtil.GRAY)
                        .append(TextUtil.makeText(" " + abilityItem.getAbilityName(), TextUtil.AQUA)));
                if (abilityItem.getAbility() instanceof Active active) {
                    TextUtil.debugText(String.format("Ability %s tagged with hotbar restriction", TextUtil.getItemNameString(active.getItem())));
                    kitItem.setSlotRestriction(HOTBAR);
                }
            }
            tagItem(item, editableItems.size(), kitItem.getSlotRestriction());
            editableItems.add(kitItem);
            inventory.setItem(slotNumber, item);
        }
    }

    private void tagItem(ItemStack item, int id, SlotRestriction restriction) {
        item.editMeta(meta -> {
            meta.getPersistentDataContainer().set(ID_KEY, PersistentDataType.INTEGER, id);
            meta.getPersistentDataContainer().set(RESTRICTION_KEY, PersistentDataType.STRING, restriction.name());
        });
    }

    private static Integer getId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta().getPersistentDataContainer().get(ID_KEY, PersistentDataType.INTEGER);
    }

    private static SlotRestriction getRestriction(ItemStack item) {
        String name = item.getItemMeta().getPersistentDataContainer()
                .get(RESTRICTION_KEY, PersistentDataType.STRING);
        return name == null ? SlotRestriction.ANY : SlotRestriction.valueOf(name);
    }

    /** Returns one lore line per misplaced item. An empty list means the layout is valid. */
    private List<Component> findInvalidItems() {
        List<Component> errors = new ArrayList<>();
        for (int index = 0; index < inventory.getSize(); index++) {
            ItemStack item = inventory.getItem(index);
            if (getId(item) == null) {
                continue;
            }
            SlotRestriction restriction = getRestriction(item);
            if (!restriction.allows(index)) {
                errors.add(TextUtil.makeText(TextUtil.getItemNameString(item) + " "
                        + restriction.getRequirement(), TextUtil.RED));
            }
        }
        return errors;
    }

    private void showErrors(List<Component> errors) {
        ItemStack button = initSelectButton();
        button.lore(errors);
        inventory.setItem(CONFIRM_SLOT, button);
    }

    private void saveSlots() {
        for (int index = 0; index < inventory.getSize(); index++) {
            ItemStack item = inventory.getItem(index);
            Integer id = getId(item);
            if (id == null) {
                continue;
            }
            int playerSlot = getCorrespondingPlayerInventorySlotNumber(index);
            TextUtil.debugText(String.format("[EditKitGUI '%s'] Saving item '%s' on chest index '%s' to inventory index '%s'",
                    playerData.getPlayer().getName(), TextUtil.getItemNameString(item), index, playerSlot), FINE);
            editableItems.get(id).setSlot(playerSlot);
        }
    }

    private int findFirstFreeSlot() {
        for (int i = 18; i < 54; i++) {
            ItemStack item = inventory.getItem(i);
            if (item == null || item.getType().isAir()) {
                return i;
            }
        }
        return OFFHAND_SLOT;
    }

    @Override
    public void interactWithGUIButtons(InventoryClickEvent event) {
        if (event.getClickedInventory() == null || event.getClickedInventory() instanceof PlayerInventory) {
            event.setCancelled(true);
            return;
        }

        int slot = event.getSlot();

        // Top two rows are buttons, armor and background. Only the offhand slot is editable.
        if (slot < 18 && slot != OFFHAND_SLOT) {
            event.setCancelled(true);
            if (!event.getCursor().getType().isAir()) {
                return;
            }
            if (slot == CONFIRM_SLOT) {
                confirm();
            } else if (slot == CANCEL_SLOT) {
                allowClose = true;
                new KitGUI(playerData, kit);
            }
            return;
        }

        InventoryAction action = event.getAction();
        if (action != InventoryAction.PICKUP_ALL
                && action != InventoryAction.PLACE_ALL
                && action != InventoryAction.SWAP_WITH_CURSOR) {
            event.setCancelled(true);
        }
    }

    private void confirm() {
        Player player = playerData.getPlayer();
        List<Component> errors = findInvalidItems();
        if (!errors.isEmpty()) {
            showErrors(errors);
            return;
        }

        saveSlots();
        allowClose = true;
        new KitGUI(playerData, kit);

        SoundUtil.playHighPitchPling(player);
        player.sendMessage(TextUtil.makeText("Saving layout: ", TextUtil.GREEN)
                .append(TextUtil.makeText(kit.getDisplayName(), TextUtil.AQUA)));
    }

    @Override
    public boolean runWhenCloseGUI(InventoryCloseEvent event) {
        Player player = playerData.getPlayer();
        ItemStack cursor = player.getItemOnCursor();
        boolean reopen = !allowClose && event.getReason() == InventoryCloseEvent.Reason.PLAYER;

        if (!cursor.getType().isAir()) {
            // Put a held item back in the layout if reopening, and never give it to the player
            if (reopen) {
                inventory.setItem(findFirstFreeSlot(), cursor.clone());
            }
            player.setItemOnCursor(null);
        }

        if (reopen) {
            // An inventory can't be opened from inside its own close event, so wait one tick
            Bukkit.getScheduler().runTask(JavaPlugin.getProvidingPlugin(EditKitGUI.class), () -> {
                if (player.isOnline()) {
                    open(player);
                }
            });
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
            return OFFHAND_SLOT;
        }
        throw new RuntimeException(String.format("[Edit Kits GUI] should not have a non inventory slot number Got '%s'", playerInventorySlot));
    }

    private static int getCorrespondingPlayerInventorySlotNumber(int chestInventorySlot) {
        if (chestInventorySlot >= 45 && chestInventorySlot < 54) {
            return chestInventorySlot - 45;
        } else if (chestInventorySlot >= 18 && chestInventorySlot < 45) {
            return chestInventorySlot - 9;
        } else if (chestInventorySlot == OFFHAND_SLOT) {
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