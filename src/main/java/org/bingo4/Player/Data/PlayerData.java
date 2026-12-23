package org.bingo4.Player.Data;

import net.kyori.adventure.audience.Audience;
import org.bingo4.Bingo4;
import org.bingo4.Items.Songs.Ability;
import org.bingo4.Items.Uncraftable.MainMenu;
import org.bingo4.MainMenuUI.Map.MapTransmitRange;
import org.bingo4.Player.Cooldowns.Death.PlayerDeath;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.bingo4.Items.ItemList.MINIMAP;
import static org.bingo4.Items.ItemList.STARTING_ELYTRA;
import static org.bukkit.attribute.Attribute.ARMOR;
import static org.bukkit.attribute.Attribute.KNOCKBACK_RESISTANCE;
import static org.bukkit.attribute.Attribute.MAX_HEALTH;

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
    private final PlayerFile playerFile;
    private final PlayerStats playerStats;
    private final PlayerInventoryTracker playerInventoryTracker;
    private final PlayerMapData playerMapData;
    private final PlayerWeapons playerItems;
    private final PlayerArmor playerArmor;
    private final PlayerKits playerKits;
    private final PlayerAbilities playerAbilities;
    private final PlayerAttributes playerAttributes;

    private final List<PlayerDataObservers> observers;

    private int playerState;
    private int playerLobbyState;

    /*Initializes a Player by associating a playerData with a player*/
    public PlayerData(Player player) {
        this.player = player;
        this.plugin = Bingo4.getInstance();
        playerFile = new PlayerFile(this);
        playerTeam = new PlayerTeam(this.plugin, this);
        playerStats = new PlayerStats(this);
        playerInventoryTracker = new PlayerInventoryTracker(this);
        playerMapData = new PlayerMapData(this);
        playerItems = new PlayerWeapons(this);
        playerArmor = new PlayerArmor(this);
        playerKits = new PlayerKits(this);
        playerAbilities = new PlayerAbilities(this);
        playerAttributes = new PlayerAttributes(this);
        playerScoreboard = new PlayerScoreboard(this);

        initPlayerState();

        observers = new ArrayList<>(List.of(
                playerTeam,
                playerStats,
                playerScoreboard,
                playerInventoryTracker,
                playerMapData,
                playerArmor,
                playerAttributes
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
        configurePlayerUponJoiningServer(player);
        for (PlayerDataObservers observer : observers) {
            observer.updatePlayer();
        }
        PlayerDeath.getInstance().playerDied(this);
    }

    /*Resets the Player back to its lobby state*/
    public void resetToLobby() {
        player.getAttribute(MAX_HEALTH).setBaseValue(20);
        player.getAttribute(ARMOR).setBaseValue(0);
        player.getAttribute(Attribute.WAYPOINT_TRANSMIT_RANGE).setBaseValue(0);
        player.getAttribute(Attribute.WAYPOINT_RECEIVE_RANGE).setBaseValue(MapTransmitRange.FARTHEST.getTransmitRange() * 2);
        removeAllAttributeModifiers(ARMOR);
        removeAllAttributeModifiers(MAX_HEALTH);
        playerAttributes.clear();
        playerArmor.clear();
        playerAbilities.unregisterAll();
        playerScoreboard.update();
        freezePlayer(false);
        clearInventoryAndEffects();
        addLobbyPotionEffects();
        getMainMenuItem();

        plugin.getLobby().resetToLobby(this);

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            Location loc = plugin.getLobby().getSpawn();
            loc.setY(loc.getY() + 102);
            player.teleport(loc);
        }, 1);

        player.setGameMode(GameMode.SURVIVAL);
        playerLobbyState = 0;
    }

    /*Resets the Player so that it can begin a new Game*/
    public void resetBeforeStartGame() {
        PlayerInventory inv = player.getInventory();
        playerAttributes.clear();
        playerArmor.clear();
        inv.clear();
        playerAbilities.unregisterAll();
        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, PotionEffect.INFINITE_DURATION, 0, false, false));
        playerKits.giveKit();
        player.setHealth(player.getAttribute(MAX_HEALTH).getValue());
        PlayerUtil.giveItem(player, STARTING_ELYTRA.item().getResult());
        player.setExperienceLevelAndProgress(0);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "advancement revoke " + player.getName() + " everything");
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "recipe give " + player.getName() + " *");
        configurePlayerUponJoiningServer(player);
    }

    public void resetForLobbyCombat() {
        clearInventoryAndEffects();
        playerAttributes.clear();
        playerArmor.clear();
        playerKits.giveKit();
        configurePlayerUponJoiningServer(player);
        player.setHealth(player.getAttribute(MAX_HEALTH).getValue());
        for (Ability ability : getPlayerAbilities().getRegisteredAbilities()) {
            plugin.getTimeline().getPlayerCooldowns().refreshCooldown(this, ability, ability.getCooldownTicks(this) / 10);
        }
        playerLobbyState = 1;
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
//        player.getAttribute(Attribute.ARMOR).setBaseValue(10);
//        Objects.requireNonNull(player.getAttribute(Attribute.JUMP_STRENGTH)).setBaseValue(0.41999998688697815);
    }

    public void configurePlayerUponJoiningServer(Player player) {
        player.activeBossBars().forEach(bossBar -> {
            Audience.audience(player).hideBossBar(bossBar);
        });
        removeAllAttributeModifiers(ARMOR);
        removeAllAttributeModifiers(MAX_HEALTH);
        removeAllAttributeModifiers(KNOCKBACK_RESISTANCE);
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

    private void clearInventoryAndEffects() {
        playerArmor.clear();
        player.getInventory().clear();
        PlayerUtil.clearEffects(this);
        Objects.requireNonNull(player.getAttribute(MAX_HEALTH)).setBaseValue(20);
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

    private void removeAllAttributeModifiers(Attribute attribute) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        for (AttributeModifier modifier : instance.getModifiers()) {
            instance.removeModifier(modifier);
        }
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

    public PlayerFile getPlayerFile() {
        return playerFile;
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

    public PlayerAbilities getPlayerAbilities() {
        return playerAbilities;
    }

    public PlayerAttributes getPlayerAttributes() {
        return playerAttributes;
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

    public boolean checkLobbyState(int... states) {
        for (int state : states) {
            if (state == this.playerLobbyState) {
                return true;
            }
        }
        return false;
    }
}