package org.bingo4.Interfaces;

import net.kyori.adventure.text.format.TextColor;
import org.bingo4.Bingo4;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Utility.ItemComparison;
import net.kyori.adventure.text.Component;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;


public abstract class AscensionGUI{
    protected final int GUISize;
    protected final Inventory inventory;
    protected final Bingo4 plugin;

    /* Creates a GUI for playerData that is GUI lines tall */
    public AscensionGUI(InventoryHolder holder, int GUILines, Component name) {
        plugin = Bingo4.getInstance();
        GUISize = GUILines * 9;
        inventory = Bukkit.createInventory(holder, GUISize, name);
    }

    /*Opens the GUI for Player player*/
    public void open(Player p) {
        p.openInventory(inventory);
        plugin.registerGUI(p, inventory, this);
    }

    /* Checks whether a player is holding item
    * Returns true if Yes
    * False Otherwise */
    protected boolean isHolding(Player p, ItemStack item) {
        ItemStack held = p.getInventory().getItemInMainHand();
//        return held.equals(item);
        return ItemComparison.equalItems(held, item);
    }

    protected static ItemStack setBackgroundItem(Inventory inventory, int... slotNumbers) {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(TextUtil.makeText("", TextUtil.DARK_GRAY));
        item.setItemMeta(meta);
        for (int i : slotNumbers) {
            inventory.setItem(i, item);
        }
        return item;
    }

    /* The standardized Explainer item */
    protected ItemStack initExplainerItem(Material material, List<Component> lore, Component name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        AttributeModifier buttonModifier = new AttributeModifier(NamespacedKey.minecraft("hide_main_menu"),
                2, AttributeModifier.Operation.ADD_NUMBER);
        meta.addAttributeModifier(Attribute.ATTACK_DAMAGE, buttonModifier);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        meta.displayName(name);
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    /* Triggers when a player interacts with an item in the GUI */
    public abstract void interactWithGUIButtons(InventoryClickEvent event);

    /* Triggers when a player closes the GUI */
    public boolean runWhenCloseGUI(InventoryCloseEvent event) {
        return true; //Stub on purpose
    }

    public boolean runWhenDragGUI(InventoryDragEvent event) {
        return true; //Stub on purpose
    }

}
