package org.bingo4.Player.Data;

import com.google.gson.JsonObject;
import org.bingo4.Bingo4;
import org.bingo4.Persistence.JsonSection;
import org.bingo4.Persistence.JsonUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A player's on/off settings. All default to true and are saved as soon as they change. */
public class PlayerSettings implements JsonSection {
    public static final String NIGHT_VISION = "night_vision";
    public static final String FOOD_DROPS = "food_drops";
    public static final String AUTO_PURCHASE_UNLOCKS = "auto_purchase_unlocks";
    public static final String CRAFT_NOTIFICATIONS = "craft_notifications";
    public static final String AUTO_TOME = "auto_tome";
    private static final List<String> KEYS =
            List.of(FOOD_DROPS, NIGHT_VISION, AUTO_PURCHASE_UNLOCKS, CRAFT_NOTIFICATIONS, AUTO_TOME);
    private static final boolean DEFAULT = true;

    private final PlayerData playerData;
    private final PlayerFile file;
    private final Map<String, Boolean> values = new HashMap<>();

    public PlayerSettings(PlayerData playerData) {
        this.playerData = playerData;
        this.file = playerData.getPlayerFile();
        file.register(this);
        migrateLegacySettings();
    }

    public boolean get(String key) {
        return values.getOrDefault(key, DEFAULT);
    }

    public void set(String key, boolean value) {
        boolean changed = get(key) != value;
        values.put(key, value);
        if (changed) {
            file.saveCommitted();
        }
    }

    public void toggle(String key) {
        set(key, !get(key));
    }

    @Override
    public String sectionName() {
        return "settings";
    }

    @Override
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        for (String key : KEYS) {
            json.addProperty(key, get(key));
        }
        return json;
    }

    @Override
    public void fromJson(JsonObject section) {
        for (String key : KEYS) {
            values.put(key, JsonUtil.getBoolean(section, key, DEFAULT));
        }
    }

    @Override
    public void fromLegacy(JsonObject root) {
        fromJson(root);
    }

    @Override
    public Collection<String> legacyKeys() {
        return KEYS;
    }

    /*Settings used to be stored on the player. Moves any that are still there into the save file, once*/
    private void migrateLegacySettings() {
        Player player = playerData.getPlayer();
        PersistentDataContainer container = player.getPersistentDataContainer();
        boolean migrated = false;
        for (String key : KEYS) {
            NamespacedKey k = new NamespacedKey(Bingo4.getInstance(), key);
            Boolean legacy = container.get(k, PersistentDataType.BOOLEAN);
            if (legacy != null) {
                values.put(key, legacy);
                container.remove(k);
                migrated = true;
            }
        }
        if (migrated) {
            file.saveCommitted();
        }
    }
}
