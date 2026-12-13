package org.bingo4.Persistence;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Null-safe getters so fromJson implementations stay short and tolerate missing/invalid keys. */
public final class JsonUtil {
    private JsonUtil() {}

    public static JsonObject getObject(JsonObject json, String key, JsonObject fallback) {
        JsonElement e = json.get(key);
        return (e != null && e.isJsonObject()) ? e.getAsJsonObject() : fallback;
    }

    public static int getInt(JsonObject json, String key, int fallback) {
        JsonElement e = json.get(key);
        if (e == null || !e.isJsonPrimitive()) return fallback;
        try {
            return e.getAsInt();
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    public static boolean getBoolean(JsonObject json, String key, boolean fallback) {
        JsonElement e = json.get(key);
        if (e == null || !e.isJsonPrimitive() || !e.getAsJsonPrimitive().isBoolean()) return fallback;
        return e.getAsBoolean();
    }

    public static String getString(JsonObject json, String key, String fallback) {
        JsonElement e = json.get(key);
        if (e == null || !e.isJsonPrimitive()) return fallback;
        return e.getAsString();
    }
}
