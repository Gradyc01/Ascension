package org.bingo4.Persistence;

import com.google.gson.JsonObject;
import org.bingo4.Utility.TextUtil;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Something that can save itself to a JSON file.
 * <p>
 * Implement {@link #toJson()} and {@link #getSavePath()}; {@link #save()} is provided.
 * Pair with {@link Readable} (or just implement {@link Persistable}) to also load it back.
 */
public interface Writable {
    /** Serialises the current state. Must not return null. */
    JsonObject toJson();

    /** File this object is saved to. */
    Path getSavePath();

    /** Hook called right before {@link #toJson()} is written, e.g. to fold session data into totals. */
    default void beforeSave() {}

    /** Hook called after a successful write, e.g. to mark the saved data as committed. */
    default void afterSave() {}

    /**
     * Writes {@link #toJson()} to {@link #getSavePath()}.
     *
     * @return true if the file was written, false if it failed (the error is logged, never thrown)
     */
    default boolean save() {
        try {
            beforeSave();
            JsonFile.write(getSavePath(), toJson());
            afterSave();
            return true;
        } catch (IOException e) {
            TextUtil.debugText("[ERROR] Failed to save " + getSavePath() + ": " + e.getMessage());
            return false;
        }
    }
}
