package org.bingo4.Items;

import org.bingo4.Interfaces.AbilityDamageHandler;
import org.bingo4.Items.Armor.*;
import org.bingo4.Items.Craftable.Craft;
import org.bingo4.Items.Craftable.Vanilla.Shield;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Items.Songs.Cornucopia;
import org.bingo4.Items.Songs.CounterFlash;
import org.bingo4.Items.Songs.Daredevil;
import org.bingo4.Items.Songs.DarkNight;
import org.bingo4.Items.Songs.DeusExMachina;
import org.bingo4.Items.Songs.EveTemptation;
import org.bingo4.Items.Songs.ExplosiveShot;
import org.bingo4.Items.Songs.ForceOfNature;
import org.bingo4.Items.Songs.Glare;
import org.bingo4.Items.Songs.GrappleLauncher;
import org.bingo4.Items.Songs.GrapplingHook;
import org.bingo4.Items.Songs.GroundPound;
import org.bingo4.Items.Songs.Blink;
import org.bingo4.Items.Songs.InstantBoomTNT;
import org.bingo4.Items.Songs.IronVortex;
import org.bingo4.Items.Songs.MinerBlessing;
import org.bingo4.Items.Songs.PhoenixAura;
import org.bingo4.Items.Songs.PhoenixTotem;
import org.bingo4.Items.Songs.Repulsor;
import org.bingo4.Items.Songs.Robinhood;
import org.bingo4.Items.Songs.Tempest;
import org.bingo4.Items.Songs.ThrowingAxe;
import org.bingo4.Items.Songs.TridentStun;
import org.bingo4.Items.Songs.UnreleasedOrdnance;
import org.bingo4.Items.Songs.Valkyrie;
import org.bingo4.Items.Uncraftable.Default.AnarchistPickaxe;
import org.bingo4.Items.Uncraftable.Default.ArtemisSpear;
import org.bingo4.Items.Uncraftable.Default.BarbarianSword;
import org.bingo4.Items.Uncraftable.Default.DefaultBow;
import org.bingo4.Items.Uncraftable.Default.DefaultSteak;
import org.bingo4.Items.Uncraftable.Default.DefaultSword;
import org.bingo4.Items.Uncraftable.Default.DefaultTool;
import org.bingo4.Items.Uncraftable.Default.AnarchistMace;
import org.bingo4.Items.Uncraftable.Default.DefaultTool2;
import org.bingo4.Items.Uncraftable.Default.ExecutionerAxe;
import org.bingo4.Items.Uncraftable.Default.PhoenixAxe;
import org.bingo4.Items.Uncraftable.Default.PoseidonTrident;
import org.bingo4.Items.Uncraftable.HadesBook.HadesBook;
import org.bingo4.Items.Uncraftable.Minimap;
import org.bingo4.Items.Uncraftable.VoidBox;

public enum ItemList {
    LEATHER_HELMET(new LeatherHelmet()),
    LEATHER_CHESTPLATE(new LeatherChestplate()),
    LEATHER_LEGGINGS(new LeatherLeggings()),
    LEATHER_BOOTS(new LeatherBoots()),
    COPPER_HELMET(new CopperHelmet()),
    COPPER_CHESTPLATE(new CopperChestplate()),
    COPPER_LEGGINGS(new CopperLeggings()),
    COPPER_BOOTS(new CopperBoots()),
    IRON_HELMET(new IronHelmet()),
    IRON_CHESTPLATE(new IronChestplate()),
    IRON_LEGGINGS(new IronLeggings()),
    IRON_BOOTS(new IronBoots()),
    GOLD_HELMET(new GoldHelmet()),
    GOLD_CHESTPLATE(new GoldChestplate()),
    GOLD_LEGGINGS(new GoldLeggings()),
    GOLD_BOOTS(new GoldBoots()),
    DIAMOND_HELMET(new DiamondHelmet()),
    DIAMOND_CHESTPLATE(new DiamondChestplate()),
    DIAMOND_LEGGINGS(new DiamondLeggings()),
    DIAMOND_BOOTS(new DiamondBoots()),
    CHAINMAIL_LEGGINGS(new ChainLeggings()),

    STARTING_ELYTRA(new StartingElytra()),

    DEFAULT_SWORD(new DefaultSword()),
    ANARCHIST_PICKAXE(new AnarchistPickaxe()),
    ARTEMIS_SPEAR(new ArtemisSpear()),
    BARBARIAN_SWORD(new BarbarianSword()),
    ARCANIST_MACE(new AnarchistMace()),
    PHOENIX_AXE(new PhoenixAxe()),
    HYPERION_AXE(new ExecutionerAxe()),
    DEFAULT_BOW(new DefaultBow()),
    POSEIDON_TRIDENT(new PoseidonTrident()),
    DEFAULT_TOOL(new DefaultTool()),
    DEFAULT_TOOL_2(new DefaultTool2()),
    DEFAULT_STEAK(new DefaultSteak()),
    MINIMAP(new Minimap()),
    VOIDBOX(new VoidBox()),
    HADES_BOOK(new HadesBook()),
    DEFAULT_SHIELD(new Shield()),

    CORNUCOPIA(new Cornucopia()),
    EVE_TEMPTATION(new EveTemptation()),
    EXPLOSIVE_SHOT(new ExplosiveShot()),
    REPULSOR(new Repulsor()),
    ROBINHOOD(new Robinhood()),
    GROUND_POUND(new GroundPound()),
    IRON_VORTEX(new IronVortex()),
    DEUS_EX_MACHINA(new DeusExMachina()),
    MINER_BLESSING(new MinerBlessing()),
    INSTANT_BOOM_TNT(new InstantBoomTNT()),
    UNRELEASED_ORDNANCE(new UnreleasedOrdnance()),
    COUNTER_FLASH(new CounterFlash()),
    GLARE(new Glare()),
    DARK_NIGHT(new DarkNight()),
    THROWING_AXE(new ThrowingAxe()),
    PHOENIX_AURA(new PhoenixAura()),
    VALKYRIE(new Valkyrie()),
    PHOENIX_TOTEM(new PhoenixTotem()),
    FORCE_OF_NATURE(new ForceOfNature()),
    TEMPEST(new Tempest()),
    TRIDENT_STUN(new TridentStun()),
    DAREDEVIL(new Daredevil()),
    GRAPPLING_HOOK(new GrapplingHook()),
    GRAPPLING_LAUNCHER(new GrappleLauncher()),
    BLINK(new Blink());

    private final CustomItem customItem;
    private final String key;

    ItemList(CustomItem customItem) {
        this.customItem = customItem;
        this.key = customItem.getKey();
    }

    public CustomItem item() {
        return customItem;
    }

    public Craft craft() {
        if (customItem instanceof Craft craft) {
            return craft;
        }
        throw new RuntimeException(String.format("%s is not a craft", customItem.getDisplayName()));
    }

    public Ability ability() {
        if (customItem instanceof Ability ability) {
            return ability;
        }
        throw new RuntimeException(String.format("%s is not a ability", customItem.getDisplayName()));
    }

    public AbilityDamageHandler damageHandler() {
        if (customItem instanceof AbilityDamageHandler handler) {
            return handler;
        }
        throw new RuntimeException(String.format("%s is not a AbilityDamageHandler", customItem.getDisplayName()));
    }


    public static ItemList fromKey(String key) {
        for (ItemList item : ItemList.values()) {
            if (item.key.equalsIgnoreCase(key)) {
                return item;
            }
        }
        return null;
    }
}
