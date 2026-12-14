package gay.ehuh.wildfireoverlimits.overrides;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Per-player local override persistence, compatible with the directory and
 * UUID-file layout used by Over The Limits 1.1.8.
 */
public final class LocalOverrideStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Float>>() {}.getType();
    private static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir()
        .resolve("FemaleGenderMod").resolve("local_overrides");

    private LocalOverrideStore() {}

    public static Path file(UUID playerId) {
        return DIRECTORY.resolve(playerId.toString() + ".json");
    }

    public static synchronized Map<String, Float> read(UUID playerId) {
        Path path = file(playerId);
        if (!Files.isRegularFile(path)) return Collections.emptyMap();
        try {
            Map<String, Float> loaded = GSON.fromJson(Files.readString(path), MAP_TYPE);
            if (loaded == null) return Collections.emptyMap();
            Map<String, Float> safe = new LinkedHashMap<>();
            for (Map.Entry<String, Float> entry : loaded.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null
                    && Float.isFinite(entry.getValue())) {
                    safe.put(entry.getKey(), entry.getValue());
                }
            }
            return Collections.unmodifiableMap(safe);
        } catch (Exception error) {
            System.err.println("[wildfireoverlimits] Could not read player overrides: " + error);
            return Collections.emptyMap();
        }
    }

    public static synchronized void write(UUID playerId, Map<String, Float> values) {
        try {
            Files.createDirectories(DIRECTORY);
            Map<String, Float> safe = new LinkedHashMap<>();
            for (Map.Entry<String, Float> entry : values.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null
                    && Float.isFinite(entry.getValue())) {
                    safe.put(entry.getKey(), entry.getValue());
                }
            }
            Files.writeString(file(playerId), GSON.toJson(safe));
        } catch (IOException error) {
            System.err.println("[wildfireoverlimits] Could not save player overrides: " + error);
        }
    }

    public static synchronized void remove(UUID playerId) {
        try {
            Files.deleteIfExists(file(playerId));
        } catch (IOException error) {
            System.err.println("[wildfireoverlimits] Could not remove player overrides: " + error);
        }
    }
}
