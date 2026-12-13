package org.bingo4.listeners;

import org.bingo4.Items.CustomItemTags;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.bingo4.Items.CustomItemTags.*;

/**
 * Enforces ItemLock rules. Register with:
 *   getServer().getPluginManager().registerEvents(new ItemLockListener(), this);
 */
public final class ItemTagsListener implements Listener {


    /** Restricted items to give back after death (when keepInventory is off). */
    private final Map<UUID, Map<Integer, ItemStack>> keptOnDeath = new HashMap<>();

    // ------------------------------------------------------------------ helpers

    private static boolean is(ItemStack item, CustomItemTags type) {
        return hasTags(item, type);
    }

    private static boolean restricted(ItemStack item) {
//        CustomItemTags lock = CustomItemTags.of(item);
//        return lock != null && lock.isRestricted();
        return hasTag(item, LOCKED_INVENTORY, LOCKED_SLOT);
    }

    private static boolean isBundle(ItemStack item) {
        return item != null && item.getType().name().endsWith("BUNDLE");
    }

    /** True for null (clicking outside the window) and for every non-player inventory. */
    private static boolean notPlayerInventory(Inventory inv) {
        return !(inv instanceof PlayerInventory);
    }

    private static boolean bypass(Player player) {
        return false;
//        return player.hasPermission(BYPASS_PERMISSION);
    }

    // ------------------------------------------------------------ inventory GUI

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player) || bypass(player) || !(e.getClickedInventory() instanceof PlayerInventory)) return;

        ItemStack current = e.getCurrentItem();   // item in the clicked slot
        ItemStack cursor = e.getCursor();         // item on the mouse
        Inventory clicked = e.getClickedInventory(); // null when clicking outside the window

        // Third item that can be involved: hotbar number key / offhand (F) swaps
        ItemStack swapped = switch (e.getClick()) {
            case NUMBER_KEY -> player.getInventory().getItem(e.getHotbarButton());
            case SWAP_OFFHAND -> player.getInventory().getItemInOffHand();
            default -> null;
        };

        // 1) LOCKED_SLOT: any interaction at all is denied.
        //    This covers left/right click (pick up, split, add to stack), shift-click,
        //    Q / Ctrl+Q, number keys, F, middle click, and double-click collect
        //    (the cursor would itself be a similar locked item).
        if (is(current, LOCKED_SLOT) || is(cursor, LOCKED_SLOT) || is(swapped, LOCKED_SLOT)) {
            e.setCancelled(true);
            return;
        }

        // 2) LOCKED_INVENTORY: must stay in the PlayerInventory.
        boolean target = notPlayerInventory(clicked);

        // Placing / swapping the cursor item into a container, crafting grid, or outside (= drop)
        if (is(cursor, LOCKED_INVENTORY) && target) {
            e.setCancelled(true);
            return;
        }
        // Number key / offhand swap that would push the item into another inventory
        if (is(swapped, LOCKED_INVENTORY) && target) {
            e.setCancelled(true);
            return;
        }
        if (is(current, LOCKED_INVENTORY)) {
            // Dropping from inside the GUI
            switch (e.getClick()) {
                case DROP, CONTROL_DROP -> {
                    e.setCancelled(true);
                    return;
                }
                default -> { }
            }
            // Shift-clicking out of the player inventory into an open container.
            // With no container open (top = CRAFTING) shift-click only moves between
            // hotbar / main / armor, which is fine.
            if (e.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY
                    && !target
                    && e.getView().getTopInventory().getType() != InventoryType.CRAFTING) {
                e.setCancelled(true);
                return;
            }
        }

        // 3) Bundles: a bundle click can absorb the other item (either direction),
        //    which would let a restricted item escape inside the bundle.
        if ((isBundle(current) && restricted(cursor)) || (isBundle(cursor) && restricted(current))) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent e) {
        if (!(e.getWhoClicked() instanceof Player player) || bypass(player)) return;

        boolean draggingRestricted = restricted(e.getOldCursor());
        InventoryView view = e.getView();

        for (int rawSlot : e.getRawSlots()) {
            // Dragging over a locked-slot stack could increase its amount
            if (is(view.getItem(rawSlot), LOCKED_SLOT)) {
                e.setCancelled(true);
                return;
            }
            // Restricted items may only be dragged across the player's own inventory
            if (draggingRestricted && notPlayerInventory(view.getInventory(rawSlot))) {
                e.setCancelled(true);
                return;
            }
        }
    }

    // ------------------------------------------------------- outside the GUI

    /** Q key while the inventory is closed (inside the GUI, Q is an InventoryClickEvent). */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent e) {
        if (bypass(e.getPlayer())) return;
        if (restricted(e.getItemDrop().getItemStack())) {
            e.setCancelled(true);
        }
    }

    /** F key while the inventory is closed. LOCKED_INVENTORY may swap (offhand is still in the inventory). */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSwapHands(PlayerSwapHandItemsEvent e) {
        if (bypass(e.getPlayer())) return;
        if (is(e.getMainHandItem(), LOCKED_SLOT) || is(e.getOffHandItem(), LOCKED_SLOT)) {
            e.setCancelled(true);
        }
    }

    // ------------------------------------- ways to lose items without the GUI

    /** Item frames, allays, etc. take the held item out of your inventory. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteractEntity(PlayerInteractEntityEvent e) {
        if (bypass(e.getPlayer())) return;
        ItemStack used = e.getPlayer().getInventory().getItem(e.getHand());
        if (restricted(used)) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onArmorStand(PlayerArmorStandManipulateEvent e) {
        if (bypass(e.getPlayer())) return;
        if (restricted(e.getPlayerItem())) {
            e.setCancelled(true);
        }
    }

    /** Placing a block shrinks the stack. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (bypass(e.getPlayer())) return;
        if (is(e.getItemInHand(), LOCKED_SLOT)) {
            e.setCancelled(true);
        }
    }

    /** Eating / drinking shrinks the stack. */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent e) {
        if (bypass(e.getPlayer())) return;
        if (is(e.getItem(), LOCKED_SLOT)) {
            e.setCancelled(true);
        }
    }

    // ------------------------------------------------------------------ death

//    /** Pulls restricted items out of the death drops and returns them on respawn, in the same slots. */
//    @EventHandler(priority = EventPriority.HIGHEST)
//    public void onDeath(PlayerDeathEvent e) {
//        if (e.getKeepInventory()) return; // inventory is kept by vanilla, nothing to do
//
//        Player player = e.getPlayer();
//        ItemStack[] contents = player.getInventory().getContents();
//        Map<Integer, ItemStack> kept = new HashMap<>();
//        for (int slot = 0; slot < contents.length; slot++) {
//            if (restricted(contents[slot])) {
//                kept.put(slot, contents[slot].clone());
//            }
//        }
//        if (kept.isEmpty()) return;
//
//        e.getDrops().removeIf(ItemTagsListener::restricted);
//        keptOnDeath.put(player.getUniqueId(), kept);
//    }
//
//    @EventHandler
//    public void onRespawn(PlayerRespawnEvent e) {
//        Map<Integer, ItemStack> kept = keptOnDeath.remove(e.getPlayer().getUniqueId());
//        if (kept == null) return;
//        kept.forEach((slot, item) -> e.getPlayer().getInventory().setItem(slot, item));
//    }
}