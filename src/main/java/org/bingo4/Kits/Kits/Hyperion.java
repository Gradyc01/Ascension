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

import static org.bingo4.Items.ItemList.DEFAULT_BOW;
import static org.bingo4.Items.ItemList.DEFAULT_SHIELD;
import static org.bingo4.Items.ItemList.DEFAULT_STEAK;
import static org.bingo4.Items.ItemList.DEFAULT_SWORD;
import static org.bingo4.Items.ItemList.DEFAULT_TOOL_2;
import static org.bingo4.Items.ItemList.GRAPPLING_HOOK;
import static org.bingo4.Items.ItemList.BLINK;
import static org.bingo4.Items.ItemList.HYPERION_AXE;
import static org.bingo4.Items.ItemList.LEATHER_BOOTS;
import static org.bingo4.Items.ItemList.LEATHER_CHESTPLATE;
import static org.bingo4.Items.ItemList.LEATHER_HELMET;
import static org.bingo4.Items.ItemList.LEATHER_LEGGINGS;
import static org.bingo4.Items.ItemList.MINIMAP;
import static org.bingo4.Items.ItemList.THROWING_AXE;
import static org.bingo4.Player.Interfaces.WeaponInfo.MELEE;
import static org.bingo4.Player.Interfaces.WeaponInfo.PROJECTILE;

public class Hyperion extends Kit {

    public Hyperion(PlayerData playerData) {
        super(playerData, initKitItems(playerData), initArmorItems(), initAbilities(), initAbilitiesDefaultSlotsIndex());
    }

    private static List<List<Ability>> initAbilities() {
        return List.of(
                List.of(THROWING_AXE.ability()),
                List.of(GRAPPLING_HOOK.ability()),
                List.of(BLINK.ability())
        );
    }

    private static List<Integer> initAbilitiesDefaultSlotsIndex() {
        return List.of(
                6,
                35,
                7
        );
    }

    private static List<KitItem> initKitItems(PlayerData playerData) {
        return new ArrayList<>(List.of(
                new WeaponItem(HYPERION_AXE, 0, MELEE, playerData),
                new WeaponItem(DEFAULT_BOW, 1, PROJECTILE, playerData),
                new KitItem(DEFAULT_STEAK.item().getKey(), DEFAULT_STEAK.item().getResult(64), 2, playerData),
                new KitItem(DEFAULT_TOOL_2, 3, playerData),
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
        return Material.GOLDEN_AXE;
    }

    @Override
    protected String initDisplayName() {
        return "Hyperion";
    }

    @Override
    protected String initKey() {
        return "hyperion";
    }

    @Override
    protected int getMaxHealth() {
        return 28;
    }
}
