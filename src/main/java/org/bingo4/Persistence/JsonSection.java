package org.bingo4.Persistence;

import com.google.gson.JsonObject;

import java.util.Collection;
import java.util.List;

/**
 * One named object inside a larger save file, e.g. "stats" or "settings".
 * A section only knows about its own data; the file that holds it (see PlayerFile) does the reading and writing.
 */
public interface JsonSection {
    /** Key of this section in the file. Must be unique within a file. */
    String sectionName();

    /** Everything in this section, including data that has not been saved before. */
    JsonObject toJson();

    /** Restores this section. Missing keys must keep their defaults. */
    void fromJson(JsonObject section);

    /**
     * Like {@link #toJson()} but only data that is already final. Used for partial saves
     * (e.g. a setting changed in the middle of a game). Defaults to {@link #toJson()}.
     */
    default JsonObject toCommittedJson() {
        return toJson();
    }

    /** Called after the file containing this section was written successfully. */
    default void afterSave() {}

    /** Called instead of {@link #fromJson} when the file has no such section but is an old flat file. */
    default void fromLegacy(JsonObject root) {}

    /** Root level keys from the old flat format that belong to this section, so they get dropped on the next save. */
    default Collection<String> legacyKeys() {
        return List.of();
    }
}
