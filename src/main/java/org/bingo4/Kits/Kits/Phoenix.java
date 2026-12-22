package org.bingo4.Kits.Kits;

import org.bingo4.Items.Songs.Ability;
import org.bingo4.Kits.ArmorItem;
import org.bingo4.Kits.KitItem;
import org.bingo4.Kits.WeaponItem;
import org.bingo4.Player.Data.PlayerData;
import org.bukkit.Material;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static org.bingo4.Items.ItemList.ARTEMIS_SPEAR;
import static org.bingo4.Items.ItemList.DEFAULT_BOW;
import static org.bingo4.Items.ItemList.DEFAULT_STEAK;
import static org.bingo4.Items.ItemList.DEFAULT_TOOL;
import static org.bingo4.Items.ItemList.EXPLOSIVE_SHOT;
import static org.bingo4.Items.ItemList.LEATHER_BOOTS;
import static org.bingo4.Items.ItemList.LEATHER_CHESTPLATE;
import static org.bingo4.Items.ItemList.LEATHER_HELMET;
import static org.bingo4.Items.ItemList.LEATHER_LEGGINGS;
import static org.bingo4.Items.ItemList.MINIMAP;
import static org.bingo4.Items.ItemList.PHOENIX_AURA;
import static org.bingo4.Items.ItemList.PHOENIX_AXE;
import static org.bingo4.Items.ItemList.PHOENIX_TOTEM;
import static org.bingo4.Items.ItemList.REPULSOR;
import static org.bingo4.Items.ItemList.ROBINHOOD;
import static org.bingo4.Items.ItemList.VALKYRIE;
import static org.bingo4.Items.ItemList.VOIDBOX;
import static org.bingo4.Player.Interfaces.WeaponInfo.MELEE;
import static org.bingo4.Player.Interfaces.WeaponInfo.PROJECTILE;

public class Phoenix extends Kit {

    public Phoenix(PlayerData playerData) {
        super(playerData, initKitItems(playerData), initArmorItems(), initAbilities(), initAbilitiesDefaultSlotsIndex());
    }

    private static List<List<Ability>> initAbilities() {
        return List.of(
                List.of(PHOENIX_AURA.ability()),
                List.of(VALKYRIE.ability()),
                List.of(PHOENIX_TOTEM.ability())
        );
    }

    private static List<Integer> initAbilitiesDefaultSlotsIndex() {
        return List.of(
                34,
                7,
                35
        );
    }

    private static List<KitItem> initKitItems(PlayerData playerData) {
        return new ArrayList<>(List.of(
                new WeaponItem(PHOENIX_AXE, 0, MELEE, playerData),
                new WeaponItem(DEFAULT_BOW, 1, PROJECTILE, playerData),
                new KitItem(DEFAULT_STEAK.item().getKey(), DEFAULT_STEAK.item().getResult(64), 2, playerData),
                new KitItem(DEFAULT_TOOL.item().getKey(), DEFAULT_TOOL.item().getResult(), 3, playerData),
                new KitItem(VOIDBOX, 4, playerData),
                new KitItem(MINIMAP, 8, playerData),
                new KitItem("default_arrow", new ItemStack(Material.ARROW), 9, playerData)
        ));
    }

    private static List<ArmorItem> initArmorItems() {
        return new ArrayList<>(List.of(
                new ArmorItem(LEATHER_HELMET, EquipmentSlot.HEAD),
                new ArmorItem(LEATHER_CHESTPLATE, EquipmentSlot.CHEST),
                new ArmorItem(LEATHER_LEGGINGS, EquipmentSlot.LEGS),
                new ArmorItem(LEATHER_BOOTS, EquipmentSlot.FEET)
        ));
    }

    @Override
    protected Material initIcon() {
        return Material.TOTEM_OF_UNDYING;
    }

    @Override
    protected String initDisplayName() {
        return "Phoenix";
    }

    @Override
    protected String initKey() {
        return "phoenix";
    }

    @Override
    protected int getMaxHealth() {
        return 16;
    }
}
