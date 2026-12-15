package gay.ehuh.wildfireoverlimits.overrides;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** JSON storage for local out-of-range values; profile hooks are version-specific. */
public final class LocalOverrideStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir()
        .resolve("FemaleGenderMod").resolve("local_overrides");
    private static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList(
        "bust_size", "breasts_xOffset", "breasts_yOffset", "breasts_zOffset",
        "breasts_cleavage", "bounce_multiplier", "floppy_multiplier"
    ));

    private LocalOverrideStore() {}
    public static List<String> getKeys() { return KEYS; }
    public static Path file(UUID playerId) { return DIRECTORY.resolve(playerId.toString() + ".json"); }
    public static synchronized boolean has(UUID playerId) { return Files.isRegularFile(file(playerId)); }

    public static synchronized Map<String, Float> read(UUID playerId) {
        Path path = file(playerId);
        if (!Files.isRegularFile(path)) return Collections.emptyMap();
        try {
            JsonObject json = new JsonParser().parse(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
            Map<String, Float> values = new LinkedHashMap<>();
            for (String key : KEYS) {
                JsonElement value = json.get(key);
                if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
                    float number = value.getAsFloat();
                    if (Float.isFinite(number)) values.put(key, number);
                }
            }
            return Collections.unmodifiableMap(values);
        } catch (Exception error) {
            System.err.println("[wildfireoverlimits] Could not read overrides for " + playerId + ": " + error);
            return Collections.emptyMap();
        }
    }

    public static synchronized void write(UUID playerId, Map<String, Float> values) {
        try {
            JsonObject json = new JsonObject();
            for (String key : KEYS) {
                Float value = values.get(key);
                if (value != null && Float.isFinite(value)) json.addProperty(key, value);
            }
            if (json.size() == 0) { remove(playerId); return; }
            Files.createDirectories(DIRECTORY);
            Files.writeString(file(playerId), GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException error) {
            System.err.println("[wildfireoverlimits] Could not save overrides for " + playerId + ": " + error);
        }
    }

    public static synchronized void remove(UUID playerId) {
        try { Files.deleteIfExists(file(playerId)); }
        catch (IOException error) { System.err.println("[wildfireoverlimits] Could not remove overrides for " + playerId + ": " + error); }
    }
}
