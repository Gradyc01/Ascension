package org.bingo4.Kits.Kits;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.kyori.adventure.text.Component;
import org.bingo4.Items.ItemList;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Kits.AbilityItem;
import org.bingo4.Kits.ArmorItem;
import org.bingo4.Kits.KitItem;
import org.bingo4.Kits.WeaponItem;
import org.bingo4.Persistence.JsonSection;
import org.bingo4.Player.Data.PlayerData;
import org.bingo4.Player.Data.PlayerUtil;
import org.bingo4.Utility.TextUtil;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.logging.Level.WARNING;
import static org.bingo4.Utility.TextUtil.AQUA;
import static org.bingo4.Utility.TextUtil.RED;
import static org.bingo4.Utility.TextUtil.YELLOW;
import static org.bingo4.Utility.TextUtil.parseLore;
import static org.bukkit.inventory.ItemFlag.HIDE_ATTRIBUTES;

public abstract class Kit implements JsonSection {
    private final PlayerData playerData;
    private final List<ArmorItem> armorItems;
    private final List<KitItem> kitItems;
    private final List<List<Ability>> abilities;
    private final List<AbilityItem> selectedAbilities;
    private final String displayName;
    private final String key;
    private final Material icon;

    private static final String PERSISTENT_ITEM_SLOT_SECTION = "kit_item_slots";
    private static final String PERSISTENT_ABILITY_SLOT_SECTION = "selected_abilities";

    public Kit(PlayerData playerData, List<KitItem> kitItems, List<ArmorItem> armorItems,
               List<List<Ability>> abilities, List<Integer> abilityDefaultSlotIndex) {
        this.playerData = playerData;
        this.kitItems = Collections.unmodifiableList(kitItems);
        this.armorItems = Collections.unmodifiableList(armorItems);
        this.abilities = Collections.unmodifiableList(abilities);
        this.selectedAbilities = getDefaultSelectedAbilities(abilities, abilityDefaultSlotIndex);
        this.displayName = initDisplayName();
        this.key = initKey();
        this.icon = initIcon();
    }

    public void giveKit() {
        giveKitItems();
        playerData.getPlayer().getAttribute(Attribute.MAX_HEALTH).setBaseValue(getMaxHealth());
    }

    protected abstract Material initIcon();
    protected abstract String initDisplayName();
    protected abstract String initKey();

    protected int getMaxHealth() {
        return 32;
    }

    private void giveKitItems() {
        Set<Integer> itemSlots = new HashSet<>();
        PlayerInventory inv = playerData.getPlayer().getInventory();
        playerData.getPlayerItems().clearRegisteredWeapons();
        for (KitItem kitItem : kitItems) {
            ItemStack item = kitItem.getItem();

            if (kitItem instanceof WeaponItem weaponItem) {
                playerData.getPlayerItems().registerPlayerWeapon(item, weaponItem.getWeaponType(), weaponItem.getComebackEnchants());
            }

            inv.setItem(kitItem.getSlot(), item);
            if (!itemSlots.add(kitItem.getSlot())) {
                PlayerUtil.giveItem(playerData.getPlayer(), item);
            }
        }
        for (AbilityItem abilityItem : selectedAbilities) {
            playerData.getPlayerAbilities().registerAbility(abilityItem.getAbility(), abilityItem.getSlot());
        }
        for (ArmorItem armorItem : armorItems) {
            playerData.getPlayerArmor().addArmorPiece(armorItem.getItem(), armorItem.getArmorSlot());
        }
        playerData.getPlayerInventoryTracker().reparseInventory();
    }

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
        JsonObject abilitiesJson = new JsonObject();
        for (AbilityItem abilityItem : getSelectedAbilities()) {
            JsonObject abilityJson = new JsonObject();
            abilityJson.addProperty("slot", abilityItem.getSlot());
            abilityJson.addProperty("key", abilityItem.getAbility().getKey());
            abilitiesJson.add(abilityItem.getItemKey(), abilityJson);
        }
        json.add(PERSISTENT_ABILITY_SLOT_SECTION, abilitiesJson);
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

        if (kit == null || !kit.has(PERSISTENT_ITEM_SLOT_SECTION) || !kit.has(PERSISTENT_ABILITY_SLOT_SECTION)) {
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

        JsonObject abilitySlots = kit.getAsJsonObject(PERSISTENT_ABILITY_SLOT_SECTION);

        for (Map.Entry<String, JsonElement> entry : abilitySlots.entrySet()) {
            try {
                String itemKey = entry.getKey();
                JsonObject jsonObject = entry.getValue().getAsJsonObject();
                AbilityItem abilityItem = getAbilityFromString(itemKey);
                if (jsonObject.has("slot")) abilityItem.setSlot(jsonObject.get("slot").getAsInt());
                if (jsonObject.has("key")) {
                    Ability ability = ItemList.fromKey(jsonObject.get("key").getAsString()).ability();
                    if (abilities.get(Integer.parseInt(itemKey)).contains(ability)) {
                        abilityItem.setAbility(ability);
                    }
                }

            } catch (Exception e) {
                TextUtil.debugText(String.format("[Kit: %s] Failed to read ability number for ability: '%s'. Exception %s",
                        getKey(), entry.getKey(), e), WARNING);
            }
        }
    }

    private AbilityItem getAbilityFromString(String key) {
        for (AbilityItem abilityItem : getSelectedAbilities()) {
            if (abilityItem.getItemKey().equals(key)) {
                return abilityItem;
            }
        }
        throw new RuntimeException(String.format("[Kit: %s] Could not find abilityItem with key '%s'", getKey(), key));
    }

    private KitItem getKitItemFromString(String key) {
        for (KitItem kitItem : getKitItems()) {
            if (kitItem.getItemKey().equals(key)) {
                return kitItem;
            }
        }
        throw new RuntimeException(String.format("[Kit: %s] Could not find kitItem with key '%s'", getKey(), key));
    }

    private static List<AbilityItem> getDefaultSelectedAbilities(List<List<Ability>> abilities, List<Integer> defaultSlotIndex) {
        if (abilities.size() != defaultSlotIndex.size()) throw new RuntimeException("Abilities & slot index not same size");
        List<AbilityItem> list = new ArrayList<>(abilities.size());
        int index = 0;
        for (List<Ability> abilityList : abilities) {
            list.add(new AbilityItem(index, abilityList.getFirst(), defaultSlotIndex.get(index)));
            index++;
        }
        return list;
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

    public List<List<Ability>> getAbilities() {
        return abilities;
    }

    public List<AbilityItem> getSelectedAbilities() {
        return selectedAbilities;
    }

    public List<Ability> getAllAbilities(int abilityNumber) {
        return abilities.get(abilityNumber);
    }

    public AbilityItem getSelectedAbility(int abilityNumber) {
        for (AbilityItem abilityItem : selectedAbilities) {
            if (abilityItem.getAbilityNumber() == abilityNumber) {
                return abilityItem;
            }
        }
        throw new RuntimeException(String.format("ability number %s does not exist in Kit %s", abilityNumber, key));
    }


    public void setSelectedAbilities(int abilityNumber, Ability ability) {
        AbilityItem abilityItem = getSelectedAbility(abilityNumber);
        abilityItem.setAbility(ability);
    }

    public ItemStack getIcon() {
        ItemStack item = new ItemStack(icon);
        ItemMeta meta = item.getItemMeta();
        meta.customName(TextUtil.makeText(getDisplayName(), TextUtil.YELLOW));
        meta.addItemFlags(HIDE_ATTRIBUTES);
        meta.lore(getStatLore());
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

    public List<Component> getStatLore() {
        return parseLore("%cHealth: %c" + getMaxHealth() + "%c♡",
                AQUA, YELLOW, RED);
    }
}
