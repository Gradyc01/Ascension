package org.bingo4.Persistence;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

/**
 * Single place that knows how to get a JsonObject on and off disk.
 * Used by the default methods of {@link Writable} and {@link Readable}.
 */
public final class JsonFile {
    private JsonFile() {}

    /**
     * Reads a JSON object from path.
     *
     * @return the object, or empty if the file does not exist
     * @throws IOException if the file exists but cannot be read or is not a valid JSON object
     */
    public static Optional<JsonObject> read(Path path) throws IOException {
        if (!Files.isRegularFile(path)) {
            return Optional.empty();
        }
        try {
            String text = Files.readString(path, StandardCharsets.UTF_8);
            return Optional.of(JsonParser.parseString(text).getAsJsonObject());
        } catch (JsonParseException | IllegalStateException e) {
            throw new IOException("Corrupt JSON in " + path + ": " + e.getMessage(), e);
        }
    }

    /**
     * Writes json to path, creating parent folders as needed.
     * The data goes to a temp file first and is then moved into place, so a crash
     * mid-write can never leave a half written (corrupt) save file behind.
     */
    public static void write(Path path, JsonObject json) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temp = path.resolveSibling(path.getFileName() + ".tmp");
        Files.writeString(temp, json.toString(), StandardCharsets.UTF_8);
        try {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
