package org.bingo4.Player.Data;

import com.google.gson.JsonObject;
import org.bingo4.Persistence.JsonSection;
import org.bingo4.Persistence.JsonUtil;
import org.bingo4.Teams.Team;
import org.bingo4.Teams.TeamStats;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A player's statistics, saved as the "stats" section of the {@link PlayerFile}.
 * Stats are counted per game in memory; the file holds lifetime totals. Saving adds what happened
 * since the previous save to those totals, so saving more than once never counts anything twice.
 * Settings live in {@link PlayerSettings}; the setting methods here just forward to it.
 */
public class PlayerStats implements PlayerDataObservers, JsonSection {
    //Settings keys (kept here so existing code keeps compiling)
    public static final String nightVisionKey = PlayerSettings.NIGHT_VISION;
    public static final String foodDropsKey = PlayerSettings.FOOD_DROPS;
    public static final String autoPurchaseUnlocks = PlayerSettings.AUTO_PURCHASE_UNLOCKS;
    public static final String craftNotifications = PlayerSettings.CRAFT_NOTIFICATIONS;
    public static final String autoTome = PlayerSettings.AUTO_TOME;

    //Stat keys (names in the save file)
    private static final String KILLS = "kills";
    private static final String DEATHS = "deaths";
    private static final String ITEMS_OBTAINED = "items_obtained";
    private static final String INVENTORY_REFRESHES = "inventory_refreshes";
    private static final String WINS = "wins";
    private static final String LOSSES = "losses";
    private static final String TOTAL_GAME_SCORE = "total_game_score";
    private static final List<String> STAT_KEYS =
            List.of(KILLS, DEATHS, ITEMS_OBTAINED, INVENTORY_REFRESHES, WINS, LOSSES, TOTAL_GAME_SCORE);

    private final PlayerData playerData;
    private final PlayerSettings settings;
    private Player player;

    //Statistics of the current game
    private int kills;
    private int deaths;
    private int itemsObtained;
    private int inventoryRefreshes;

    /*Lifetime totals as of the last load/save*/
    private final Map<String, Integer> lifetime = new HashMap<>();
    /*How much of this game's stats are already inside lifetime*/
    private final Map<String, Integer> flushed = new HashMap<>();

    public PlayerStats(PlayerData playerData) {
        this.playerData = playerData;
        this.player = playerData.getPlayer();
        playerData.getPlayerFile().register(this);
        this.settings = new PlayerSettings(playerData);
    }

    // ------------------------------------------------------------------ settings

    public PlayerSettings getSettings() {
        return settings;
    }

    public boolean getSetting(String key) {
        return settings.get(key);
    }

    public void setSetting(String key, boolean value) {
        settings.set(key, value);
    }

    public void booleanSwitch(String key) {
        settings.toggle(key);
    }

    // ------------------------------------------------------------------ stats

    public void addKill() {
        kills++;
        playerData.getPlayerScoreboard().update();
    }

    public void addInventoryRefresh() {
        inventoryRefreshes++;
    }

    public int getInventoryRefreshes() {
        return inventoryRefreshes;
    }

    public int getKills() {
        return kills;
    }

    public int getItemsObtained() {
        return itemsObtained;
    }

    public void addItemsObtained() {
        itemsObtained++;
    }

    public int getDeaths() {
        return deaths;
    }

    public void setDeaths(int deaths) {
        this.deaths = deaths;
    }

    public void addDeaths(int deaths) {
        setDeaths(this.deaths + deaths);
    }

    public void addDeath() {
        deaths++;
    }

    @Override
    public void updatePlayer() {
        player = playerData.getPlayer();
    }

    // ------------------------------------------------------------------ persistence

    /*Saves the whole player file (all sections)*/
    public boolean save() {
        return playerData.getPlayerFile().save();
    }

    @Override
    public String sectionName() {
        return "stats";
    }

    /*Lifetime total for stat, including this game's stats that have not been saved yet*/
    private int total(String stat, Map<String, Integer> current) {
        return lifetime.getOrDefault(stat, 0) + current.getOrDefault(stat, 0) - flushed.getOrDefault(stat, 0);
    }

    /*This game's value for every stat*/
    private Map<String, Integer> currentGameStats() {
        Map<String, Integer> current = new LinkedHashMap<>();
        current.put(KILLS, kills);
        current.put(DEATHS, deaths);
        current.put(ITEMS_OBTAINED, itemsObtained);
        current.put(INVENTORY_REFRESHES, inventoryRefreshes);

        Team team = playerData.getPlayerTeam().getTeam();
        TeamStats teamStats = team == null ? null : team.getTeamStats();
        current.put(WINS, teamStats != null && teamStats.isWin() ? 1 : 0);
        current.put(LOSSES, teamStats != null && !teamStats.isWin() ? 1 : 0);
        current.put(TOTAL_GAME_SCORE, teamStats != null ? teamStats.getGameScore() : 0);
        return current;
    }

    private JsonObject buildJson(Map<String, Integer> current) {
        JsonObject json = new JsonObject();
        for (String stat : STAT_KEYS) {
            json.addProperty(stat, total(stat, current));
        }
        return json;
    }

    @Override
    public JsonObject toJson() {
        return buildJson(currentGameStats());
    }

    /*Leaves this game's unsaved stats out, so a settings change can't record a half finished game*/
    @Override
    public JsonObject toCommittedJson() {
        return buildJson(flushed);
    }

    /*A successful save means this game's stats are now part of the lifetime totals*/
    @Override
    public void afterSave() {
        Map<String, Integer> current = currentGameStats();
        for (String stat : STAT_KEYS) {
            lifetime.put(stat, total(stat, current));
            flushed.put(stat, current.get(stat));
        }
    }

    @Override
    public void fromJson(JsonObject section) {
        for (String stat : STAT_KEYS) {
            lifetime.put(stat, JsonUtil.getInt(section, stat, 0));
        }
    }

    @Override
    public void fromLegacy(JsonObject root) {
        fromJson(root);
    }

    @Override
    public Collection<String> legacyKeys() {
        return STAT_KEYS;
    }
}
