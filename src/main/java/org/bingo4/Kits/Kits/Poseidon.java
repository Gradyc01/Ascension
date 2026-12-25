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
import static org.bingo4.Items.ItemList.DEFAULT_STEAK;
import static org.bingo4.Items.ItemList.DEFAULT_TOOL_2;
import static org.bingo4.Items.ItemList.FORCE_OF_NATURE;
import static org.bingo4.Items.ItemList.LEATHER_BOOTS;
import static org.bingo4.Items.ItemList.LEATHER_CHESTPLATE;
import static org.bingo4.Items.ItemList.LEATHER_HELMET;
import static org.bingo4.Items.ItemList.LEATHER_LEGGINGS;
import static org.bingo4.Items.ItemList.MINIMAP;
import static org.bingo4.Items.ItemList.PHOENIX_AURA;
import static org.bingo4.Items.ItemList.PHOENIX_AXE;
import static org.bingo4.Items.ItemList.PHOENIX_TOTEM;
import static org.bingo4.Items.ItemList.POSEIDON_TRIDENT;
import static org.bingo4.Items.ItemList.TEMPEST;
import static org.bingo4.Items.ItemList.TRIDENT_STUN;
import static org.bingo4.Items.ItemList.VALKYRIE;
import static org.bingo4.Player.Interfaces.WeaponInfo.MELEE;
import static org.bingo4.Player.Interfaces.WeaponInfo.PROJECTILE;

public class Poseidon extends Kit {

    public Poseidon(PlayerData playerData) {
        super(playerData, initKitItems(playerData), initArmorItems(), initAbilities(), initAbilitiesDefaultSlotsIndex());
    }

    private static List<List<Ability>> initAbilities() {
        return List.of(
                List.of(FORCE_OF_NATURE.ability()),
                List.of(TEMPEST.ability()),
                List.of(TRIDENT_STUN.ability())
        );
    }

    private static List<Integer> initAbilitiesDefaultSlotsIndex() {
        return List.of(
                34,
                6,
                7
        );
    }

    private static List<KitItem> initKitItems(PlayerData playerData) {
        return new ArrayList<>(List.of(
                new WeaponItem(POSEIDON_TRIDENT, 0, PROJECTILE, playerData),
                new WeaponItem(POSEIDON_TRIDENT, 1, PROJECTILE, playerData),
                new KitItem(DEFAULT_STEAK.item().getKey(), DEFAULT_STEAK.item().getResult(64), 2, playerData),
                new KitItem(DEFAULT_TOOL_2, 3, playerData),
                new KitItem(MINIMAP, 8, playerData)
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
        return Material.TRIDENT;
    }

    @Override
    protected String initDisplayName() {
        return "Poseidon";
    }

    @Override
    protected String initKey() {
        return "poseidon";
    }

    @Override
    protected int getMaxHealth() {
        return 28;
    }
}
