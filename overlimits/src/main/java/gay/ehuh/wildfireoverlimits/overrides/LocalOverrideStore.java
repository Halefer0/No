package gay.ehuh.wildfireoverlimits.overrides;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.wildfire.main.entitydata.Breasts;
import com.wildfire.main.entitydata.PlayerConfig;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persists only values which exceed Female Gender Mod's stock 3.0.1 ranges.
 * This is intentionally local-player-only; it never overwrites remote profiles.
 */
public final class LocalOverrideStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir()
        .resolve("FemaleGenderMod").resolve("local_overrides");

    private LocalOverrideStore() {}

    public static Path file(UUID playerId) { return DIRECTORY.resolve(playerId.toString() + ".json"); }
    public static synchronized boolean has(UUID playerId) { return Files.isRegularFile(file(playerId)); }

    public static synchronized Map<String, Float> read(UUID playerId) {
        Path path = file(playerId);
        if (!Files.isRegularFile(path)) return Collections.emptyMap();
        try {
            JsonObject json = new JsonParser().parse(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
            Map<String, Float> values = new LinkedHashMap<>();
            for (String key : new String[]{"bust_size", "breasts_xOffset", "breasts_yOffset",
                    "breasts_zOffset", "bounce_multiplier", "floppy_multiplier"}) {
                JsonElement value = json.get(key);
                if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
                    float number = value.getAsFloat();
                    if (Float.isFinite(number)) values.put(key, number);
                }
            }
            return Collections.unmodifiableMap(values);
        } catch (Exception error) {
            System.err.println("[wildfireoverlimits] Could not read local overrides for " + playerId + ": " + error);
            return Collections.emptyMap();
        }
    }

    public static synchronized void save(PlayerConfig player) {
        if (player == null) return;
        Map<String, Float> values = new LinkedHashMap<>();
        addIfOutside(values, "bust_size", player.getBustSize(), 0.0F, 0.8F);
        Breasts breasts = player.getBreasts();
        addIfOutside(values, "breasts_xOffset", breasts.getXOffset(), -1.0F, 1.0F);
        addIfOutside(values, "breasts_yOffset", breasts.getYOffset(), -1.0F, 1.0F);
        addIfOutside(values, "breasts_zOffset", breasts.getZOffset(), -1.0F, 0.0F);
        addIfOutside(values, "bounce_multiplier", player.getBounceMultiplier(), 0.0F, 0.5F);
        addIfOutside(values, "floppy_multiplier", player.getFloppiness(), 0.25F, 1.0F);
        write(player.uuid, values);
    }

    private static void addIfOutside(Map<String, Float> values, String key, float value, float min, float max) {
        if (Float.isFinite(value) && (value < min || value > max)) values.put(key, value);
    }

    public static synchronized void write(UUID playerId, Map<String, Float> values) {
        try {
            JsonObject json = new JsonObject();
            for (Map.Entry<String, Float> entry : values.entrySet()) {
                Float value = entry.getValue();
                if (value != null && Float.isFinite(value)) json.addProperty(entry.getKey(), value);
            }
            if (json.size() == 0) { remove(playerId); return; }
            Files.createDirectories(DIRECTORY);
            Files.writeString(file(playerId), GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException error) {
            System.err.println("[wildfireoverlimits] Could not save local overrides for " + playerId + ": " + error);
        }
    }

    public static void apply(PlayerConfig player) {
        if (player == null) return;
        Map<String, Float> values = read(player.uuid);
        if (values.isEmpty()) return;
        Float value;
        if ((value = values.get("bust_size")) != null) player.updateBustSize(value);
        Breasts breasts = player.getBreasts();
        if ((value = values.get("breasts_xOffset")) != null) breasts.updateXOffset(value);
        if ((value = values.get("breasts_yOffset")) != null) breasts.updateYOffset(value);
        if ((value = values.get("breasts_zOffset")) != null) breasts.updateZOffset(value);
        if ((value = values.get("bounce_multiplier")) != null) player.updateBounceMultiplier(value);
        if ((value = values.get("floppy_multiplier")) != null) player.updateFloppiness(value);
    }

    public static synchronized void remove(UUID playerId) {
        try { Files.deleteIfExists(file(playerId)); }
        catch (IOException error) { System.err.println("[wildfireoverlimits] Could not remove local overrides for " + playerId + ": " + error); }
    }
}
