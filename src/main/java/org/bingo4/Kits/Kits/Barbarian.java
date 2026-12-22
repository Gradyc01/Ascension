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

import static org.bingo4.Items.ItemList.BARBARIAN_SWORD;
import static org.bingo4.Items.ItemList.DEFAULT_BOW;
import static org.bingo4.Items.ItemList.DEFAULT_STEAK;
import static org.bingo4.Items.ItemList.DEFAULT_SWORD;
import static org.bingo4.Items.ItemList.DEFAULT_TOOL;
import static org.bingo4.Items.ItemList.DEUS_EX_MACHINA;
import static org.bingo4.Items.ItemList.GROUND_POUND;
import static org.bingo4.Items.ItemList.IRON_VORTEX;
import static org.bingo4.Items.ItemList.LEATHER_BOOTS;
import static org.bingo4.Items.ItemList.LEATHER_CHESTPLATE;
import static org.bingo4.Items.ItemList.LEATHER_HELMET;
import static org.bingo4.Items.ItemList.LEATHER_LEGGINGS;
import static org.bingo4.Items.ItemList.MINIMAP;
import static org.bingo4.Items.ItemList.ROBINHOOD;
import static org.bingo4.Items.ItemList.VOIDBOX;
import static org.bingo4.Player.Interfaces.WeaponInfo.MELEE;
import static org.bingo4.Player.Interfaces.WeaponInfo.PROJECTILE;

public class Barbarian extends Kit {

    public Barbarian(PlayerData playerData) {
        super(playerData, initKitItems(playerData), initArmorItems(), initAbilities(), initAbilitiesDefaultSlotsIndex());
    }

    private static List<List<Ability>> initAbilities() {
        return List.of(
                List.of(GROUND_POUND.ability()),
                List.of(IRON_VORTEX.ability()),
                List.of(DEUS_EX_MACHINA.ability())
        );
    }

    private static List<Integer> initAbilitiesDefaultSlotsIndex() {
        return List.of(
                5,
                6,
                7
        );
    }

    private static List<KitItem> initKitItems(PlayerData playerData) {
        return new ArrayList<>(List.of(
                new WeaponItem(BARBARIAN_SWORD, 0, MELEE, playerData),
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
        return Material.DIAMOND_SWORD;
    }

    @Override
    protected String initDisplayName() {
        return "Barbarian";
    }

    @Override
    public String getFullDisplayName() {
        return "Songs of the Barbarian";
    }

    @Override
    protected String initKey() {
        return "barbarian";
    }

    @Override
    protected int getMaxHealth() {
        return 40;
    }
}
