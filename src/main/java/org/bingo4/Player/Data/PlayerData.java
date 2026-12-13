package org.bingo4.Player.Data;

import org.bingo4.Bingo4;
import org.bingo4.Items.ItemList;
import org.bingo4.Items.Uncraftable.Default.*;
import org.bingo4.Items.Uncraftable.MainMenu;
import org.bingo4.Items.Uncraftable.Minimap;
import org.bingo4.Items.Uncraftable.VoidBox;
import org.bingo4.Kits.Heroes.Kit;
import org.bingo4.MainMenuUI.Map.MapTransmitRange;
import org.bingo4.Player.Cooldowns.Death.PlayerDeath;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.bingo4.Items.ItemList.DEFAULT_BOW;
import static org.bingo4.Items.ItemList.DEFAULT_STEAK;
import static org.bingo4.Items.ItemList.DEFAULT_SWORD;
import static org.bingo4.Items.ItemList.DEFAULT_TOOL;
import static org.bingo4.Items.ItemList.LEATHER_BOOTS;
import static org.bingo4.Items.ItemList.LEATHER_CHESTPLATE;
import static org.bingo4.Items.ItemList.LEATHER_HELMET;
import static org.bingo4.Items.ItemList.LEATHER_LEGGINGS;
import static org.bingo4.Items.ItemList.MINIMAP;
import static org.bingo4.Items.ItemList.STARTING_ELYTRA;
import static org.bingo4.Items.ItemList.VOIDBOX;
import static org.bingo4.Player.Interfaces.WeaponInfo.MELEE;
import static org.bingo4.Player.Interfaces.WeaponInfo.PROJECTILE;

public class PlayerData {
    private Player player;
    private final Bingo4 plugin;
    public final static int STATE_ALIVE = 1;
    public final static int STATE_DEAD = 2;
    public final static int STATE_SPECTATING = 3;
    public final static int STATE_RESPAWNING = 4;

    //Extra Player Data
    private final PlayerScoreboard playerScoreboard;
    private final PlayerTeam playerTeam;
    private final PlayerStats playerStats;
    private final PlayerInventoryTracker playerInventoryTracker;
    private final PlayerMapData playerMapData;
    private final PlayerWeapons playerItems;
    private final PlayerArmor playerArmor;
    private final PlayerKits playerKits;

    private final List<PlayerDataObservers> observers;

    private int playerState;

    /*Initializes a Player by associating a playerData with a player*/
    public PlayerData(Player player) {
        this.player = player;
        this.plugin = Bingo4.getInstance();
        playerTeam = new PlayerTeam(this.plugin, this);
        playerStats = new PlayerStats(this);
        playerScoreboard = new PlayerScoreboard(this);
        playerInventoryTracker = new PlayerInventoryTracker(this);
        playerMapData = new PlayerMapData(this);
        playerItems = new PlayerWeapons(this);
        playerArmor = new PlayerArmor(this);
        playerKits = new PlayerKits(this);

        initPlayerState();

        observers = new ArrayList<>(List.of(
                playerTeam,
                playerStats,
                playerScoreboard,
                playerInventoryTracker,
                playerMapData,
                playerArmor
        ));
    }

    private void initPlayerState() {
        if (plugin.getGameState().inGame()) {
            playerState = STATE_SPECTATING;
        } else {
            playerState = STATE_ALIVE;
        }
        PlayerUtil.changePlayerVisibility(this);
    }

    /*Re-initializes the Player after they re-login*/
    public void reInitPlayer(Player player) {
        this.player = player;
        for (PlayerDataObservers observer : observers) {
            observer.updatePlayer();
        }
        configurePlayerUponJoiningServer(player);
        PlayerDeath.getInstance().playerDied(this);
    }

    /*Resets the Player back to its lobby state*/
    public void resetToLobby() {
        player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20);
        player.getAttribute(Attribute.ARMOR).setBaseValue(0);
        player.getAttribute(Attribute.WAYPOINT_TRANSMIT_RANGE).setBaseValue(0);
        player.getAttribute(Attribute.WAYPOINT_RECEIVE_RANGE).setBaseValue(MapTransmitRange.FARTHEST.getTransmitRange() * 2);
        freezePlayer(false);
        clearInventoryAndEffects();
        addLobbyPotionEffects();
        getMainMenuItem();

        plugin.getLobby().resetToLobby(this);

        Location loc = plugin.getLobby().getSpawn().clone();
        loc.setY(loc.getY() + 102);
        player.teleport(loc);
        player.setGameMode(GameMode.SURVIVAL);
    }

    /*Resets the Player so that it can begin a new Game*/
    public void resetBeforeStartGame() {
        PlayerInventory inv = player.getInventory();
        playerArmor.clear();
        inv.clear();
        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, PotionEffect.INFINITE_DURATION, 0, false, false));
        getMainMenuItem();
        PlayerUtil.giveItem(player,
                playerItems.registerPlayerWeapon(DEFAULT_SWORD.item().getResult(), MELEE),
                playerItems.registerPlayerWeapon(DEFAULT_BOW.item().getResult(), PROJECTILE),
                LEATHER_BOOTS.item().getResult(),
                LEATHER_CHESTPLATE.item().getResult(),
                LEATHER_HELMET.item().getResult(),
                LEATHER_LEGGINGS.item().getResult(),
                STARTING_ELYTRA.item().getResult(),
                DEFAULT_TOOL.item().getResult(),
                new ItemStack(Material.ARROW),
                VOIDBOX.item().getResult());
        player.setExperienceLevelAndProgress(0);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "advancement revoke " + player.getName() + " everything");
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "recipe give " + player.getName() + " *");
        giveStartingFood();
        configurePlayerUponJoiningServer(player);
    }

    /*Gives the player the effects and movement it should have after the game countdown
     * Takes in gracePeriodDuration as input depending on how long Grace Period is*/
    public void resetAfterStartGame(int gracePeriodDuration) {
        PlayerUtil.clearEffects(this);
        addPlayerPotionEffect(PotionEffectType.SPEED, Math.min(gracePeriodDuration, 3), 1);
        addPlayerPotionEffect(PotionEffectType.HASTE, Math.min(gracePeriodDuration, 2), 1);
        addPlayerPotionEffect(PotionEffectType.HASTE, Math.min(gracePeriodDuration, 1), 2);
        addPlayerPotionEffect(PotionEffectType.ABSORPTION, gracePeriodDuration, 4);
        addPlayerPotionEffect(PotionEffectType.RESISTANCE, Math.min(gracePeriodDuration + 0.25, 1), 4);
        addPlayerPotionEffect(PotionEffectType.REGENERATION, 0.05, 9);
        player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(32);
//        player.getAttribute(Attribute.ARMOR).setBaseValue(10);
//        Objects.requireNonNull(player.getAttribute(Attribute.JUMP_STRENGTH)).setBaseValue(0.41999998688697815);
    }

    public void configurePlayerUponJoiningServer(Player player) {
        player.setSaturatedRegenRate(80);
    }

    /*Freezes the player in place and doesn't allow them to move if 'freeze' is true else unfreezes them if 'freeze' is false*/
    public void freezePlayer(boolean freeze) {
        if (!freeze) {
            player.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0.1);
            player.getAttribute(Attribute.JUMP_STRENGTH).setBaseValue(0.41999998688697815);
        } else {
            player.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(0);
            player.getAttribute(Attribute.JUMP_STRENGTH).setBaseValue(0);
        }
    }


    private void addPlayerPotionEffect(PotionEffectType effect, double minutes, int amplifier) {
        player.addPotionEffect(new PotionEffect(effect, (int) (minutes * 60 * 20), amplifier, false, false));
    }
    private void giveStartingFood() {
//        ItemStack food = new ItemStack(Material.COOKED_BEEF, 64);
//        ItemMeta meta = food.getItemMeta();
//        meta.addEnchant(Enchantment.INFINITY, 1, true);
//        food.setItemMeta(meta);
//        player.getInventory().addItem(food);
        player.getInventory().addItem(DEFAULT_STEAK.item().getResult(64));
    }
    private void clearInventoryAndEffects() {
        playerArmor.clear();
        player.getInventory().clear();
        PlayerUtil.clearEffects(this);
        Objects.requireNonNull(player.getAttribute(Attribute.MAX_HEALTH)).setBaseValue(20);
    }
    private void getMainMenuItem() {
        if (plugin.getGameState().inGame()) {
            player.getInventory().setItem(8, MINIMAP.item().getResult(this));
        } else {
            player.getInventory().setItem(8, MainMenu.getInstance().getResult());
        }
    }
    private void addLobbyPotionEffects() {
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, PotionEffect.INFINITE_DURATION, 4, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, PotionEffect.INFINITE_DURATION, 0, false, false));
    }

    public PlayerTeam getPlayerTeam() {
        return playerTeam;
    }

    public Player getPlayer() {
        return player;
    }

    public PlayerScoreboard getPlayerScoreboard() {
        return playerScoreboard;
    }

    public PlayerStats getPlayerStats() {
        return playerStats;
    }

    public PlayerInventoryTracker getPlayerInventoryTracker() {
        return playerInventoryTracker;
    }

    public PlayerMapData getPlayerMapData() {
        return playerMapData;
    }

    public PlayerArmor getPlayerArmor() {
        return playerArmor;
    }

    public PlayerWeapons getPlayerItems() {
        return playerItems;
    }

    public PlayerKits getPlayerKits() {
        return playerKits;
    }

    public int getPlayerState() {
        return playerState;
    }

    /*Sets the player to Player State playerState*/
    public void setPlayerState(int playerState) {
        this.playerState = playerState;
    }

    public boolean checkState(int... states) {
        for (int state : states) {
            if (state == this.playerState) {
                return true;
            }
        }
        return false;
    }
}