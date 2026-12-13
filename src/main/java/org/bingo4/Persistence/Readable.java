package org.bingo4.Persistence;

import com.google.gson.JsonObject;
import org.bingo4.Utility.TextUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Something that can restore itself from a JSON file. Counterpart of {@link Writable}.
 * <p>
 * Note: this intentionally shares its name with java.lang.Readable; inside this package (or with an
 * explicit import) this one wins.
 */
public interface Readable {
    /**
     * Restores state from json. Must tolerate missing keys by keeping defaults,
     * so that save files written by older versions still load.
     */
    void fromJson(JsonObject json);

    /** File this object is loaded from. */
    Path getSavePath();

    /** Hook called after {@link #fromJson(JsonObject)} succeeded. */
    default void afterLoad() {}

    /**
     * Loads {@link #getSavePath()} into this object.
     *
     * @return true if a save file existed and was loaded; false if there was no file
     *         (first time) or it could not be read (logged). The object is left untouched in that case.
     */
    default boolean load() {
        try {
            Optional<JsonObject> json = JsonFile.read(getSavePath());
            if (json.isEmpty()) {
                return false;
            }
            fromJson(json.get());
            afterLoad();
            return true;
        } catch (IOException e) {
            TextUtil.debugText("[ERROR] Failed to load " + getSavePath() + ": " + e.getMessage());
            return false;
        }
    }
}
