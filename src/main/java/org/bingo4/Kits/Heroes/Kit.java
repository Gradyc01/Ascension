package org.bingo4.Kits.Heroes;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.bingo4.Kits.ArmorItem;
import org.bingo4.Kits.KitItem;
import org.bingo4.Kits.WeaponItem;
import org.bingo4.Persistence.JsonSection;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.logging.Level.WARNING;
import static org.bukkit.inventory.ItemFlag.HIDE_ATTRIBUTES;

public abstract class Kit implements JsonSection {
    private final PlayerData playerData;
    private final List<ArmorItem> armorItems;
    private final List<KitItem> kitItems;
    private final String displayName;
    private final String key;
    private final Material icon;

    private static final String PERSISTENT_ITEM_SLOT_SECTION = "kit_item_slots";

    public Kit(PlayerData playerData, List<KitItem> kitItems, List<ArmorItem> armorItems) {
        this.playerData = playerData;
        this.kitItems = Collections.unmodifiableList(kitItems);
        this.armorItems = Collections.unmodifiableList(armorItems);
        this.displayName = initDisplayName();
        this.key = initKey();
        this.icon = initIcon();
    }

    public void giveKitItems() {
        Set<Integer> itemSlots = new HashSet<>();
        PlayerInventory inv = playerData.getPlayer().getInventory();
        for (KitItem kitItem : kitItems) {
            ItemStack item = kitItem.getItem();

            if (kitItem instanceof WeaponItem weaponItem) {
                playerData.getPlayerItems().registerPlayerWeapon(item, weaponItem.getWeaponType());
            }

            inv.setItem(kitItem.getSlot(), item);
            if (!itemSlots.add(kitItem.getSlot())) {
                PlayerUtil.giveItem(playerData.getPlayer(), item);
            }
        }
        for (ArmorItem armorItem : armorItems) {
            playerData.getPlayerArmor().addArmorPiece(armorItem.getItem(), armorItem.getArmorSlot());
        }
        playerData.getPlayerInventoryTracker().reparseInventory();
    }

    protected abstract Material initIcon();
    protected abstract String initDisplayName();
    protected abstract String initKey();

    @Override
    public String sectionName() {
        return getKey();
    }

    @Override
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("name", sectionName());
        JsonObject kitItems = new JsonObject();
        for (KitItem kitItem : getKitItems()) {
            kitItems.addProperty(kitItem.getItemKey(), kitItem.getSlot());
        }
        json.add(PERSISTENT_ITEM_SLOT_SECTION, kitItems);
        return json;
    }

    @Override
    public void fromJson(JsonObject section) {
        if (!section.has(sectionName())) {
            TextUtil.debugText(String.format("Kit Section name '%s' is not inside of the json object %s",
                    sectionName(), section), WARNING);
            return;
        }

        JsonObject kit = section.getAsJsonObject(sectionName());

        if (kit == null || !kit.has(PERSISTENT_ITEM_SLOT_SECTION)) {
            return;
        }

        JsonObject itemSlots = kit.getAsJsonObject(PERSISTENT_ITEM_SLOT_SECTION);

        for (Map.Entry<String, JsonElement> entry : itemSlots.entrySet()) {
            try {
                String itemKey = entry.getKey();
                int slotNumber = entry.getValue().getAsInt();
                KitItem kitItem = getKitItemFromString(itemKey);
                kitItem.setSlot(slotNumber);
            } catch (Exception e) {
                TextUtil.debugText(String.format("[Kit: %s] Failed to read slot number for item: '%s'. Exception %s",
                        getKey(), entry.getKey(), e), WARNING);
            }

        }
    }

    private KitItem getKitItemFromString(String key) {
        for (KitItem kitItem : getKitItems()) {
            if (kitItem.getItemKey().equals(key)) {
                return kitItem;
            }
        }
        throw new RuntimeException(String.format("[Kit: %s] Could not find kitItem with key '%s'", getKey(), key));
    }

    //Getters

    public PlayerData getPlayerData() {
        return playerData;
    }

    public List<ArmorItem> getArmorItems() {
        return armorItems;
    }

    public List<KitItem> getKitItems() {
        return kitItems;
    }

    public ItemStack getIcon() {
        ItemStack item = new ItemStack(icon);
        ItemMeta meta = item.getItemMeta();
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.YELLOW));
        meta.addItemFlags(HIDE_ATTRIBUTES);
        item.setItemMeta(meta);
        return item;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getFullDisplayName() {
        return "Songs of " + displayName;
    }

    public String getKey() {
        return key;
    }
}
