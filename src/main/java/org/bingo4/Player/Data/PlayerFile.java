package org.bingo4.Player.Data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.bingo4.Persistence.JsonFile;
import org.bingo4.Persistence.JsonSection;
import org.bingo4.Persistence.Persistable;
import org.bingo4.Utility.TextUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The save file of one player: {@code ./plugins/Ascension/PlayerData/<uuid>.json}.
 * <pre>
 * { "name": "...", "stats": { ... }, "settings": { ... }, ...one object per section }
 * </pre>
 * The file is read once when this is created. A class that wants to persist data implements
 * {@link JsonSection} and calls {@link #register(JsonSection)}; it is handed its data right away.
 * Sections only ever write their own object, and objects nobody has registered are kept as they are.
 */
public class PlayerFile implements Persistable {
    private static final String SAVE_FOLDER = "./plugins/Ascension/PlayerData/";
    private static final String NAME_KEY = "name";

    private final PlayerData playerData;
    private final Path savePath;
    private final List<JsonSection> sections = new ArrayList<>();
    /*The file as it was when loaded; what sections are given, and the source of objects nobody registered*/
    private JsonObject loaded = new JsonObject();
    private final boolean existed;

    public PlayerFile(PlayerData playerData) {
        this.playerData = playerData;
        this.savePath = Paths.get(SAVE_FOLDER + playerData.getPlayer().getUniqueId() + ".json");
        this.existed = load();
    }

    /*Adds a section and gives it the data that was in the file*/
    public void register(JsonSection section) {
        for (JsonSection s : sections) {
            if (s.sectionName().equals(section.sectionName())) {
                throw new IllegalArgumentException("Duplicate section: " + section.sectionName());
            }
        }
        sections.add(section);
        if (!existed) return;

        JsonElement data = loaded.get(section.sectionName());
        if (data != null && data.isJsonObject()) {
            section.fromJson(data.getAsJsonObject());
        } else {
            section.fromLegacy(loaded);
        }
    }

    /*Writes only the data that is final, see JsonSection.toCommittedJson()*/
    public boolean saveCommitted() {
        try {
            JsonFile.write(savePath, build(true));
            return true;
        } catch (IOException e) {
            TextUtil.debugText("[ERROR] Failed to save " + savePath + ": " + e.getMessage());
            return false;
        }
    }

    private JsonObject build(boolean committedOnly) {
        JsonObject json = new JsonObject();
        json.addProperty(NAME_KEY, playerData.getPlayer().getName());
        for (JsonSection section : sections) {
            json.add(section.sectionName(), committedOnly ? section.toCommittedJson() : section.toJson());
        }
        //keep whatever else was in the file, except old flat keys that sections have since taken over
        for (Map.Entry<String, JsonElement> entry : loaded.entrySet()) {
            if (!json.has(entry.getKey()) && !isLegacyKey(entry.getKey())) {
                json.add(entry.getKey(), entry.getValue().deepCopy());
            }
        }
        return json;
    }

    private boolean isLegacyKey(String key) {
        for (JsonSection section : sections) {
            if (section.legacyKeys().contains(key)) return true;
        }
        return false;
    }

    @Override
    public JsonObject toJson() {
        return build(false);
    }

    @Override
    public void fromJson(JsonObject json) {
        loaded = json.deepCopy();
    }

    @Override
    public void afterSave() {
        sections.forEach(JsonSection::afterSave);
    }

    @Override
    public Path getSavePath() {
        return savePath;
    }
}
