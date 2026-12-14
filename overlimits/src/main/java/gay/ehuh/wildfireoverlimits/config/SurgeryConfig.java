package gay.ehuh.wildfireoverlimits.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Port of the 1.1.8 limits file contract. The defaults and key names match
 * the supplied binary; runtime injection into Female Gender's config keys
 * is a separate integration step.
 */
public final class SurgeryConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
        .resolve("boobaoverlimit").resolve("boobs_limits.json");
    private static SurgeryConfig instance;

    private double bustSizeMax = 4.0;
    private double bustOffsetXMin = -4.0;
    private double bustOffsetXMax = 4.0;
    private double bustOffsetYMin = -4.0;
    private double bustOffsetYMax = 4.0;
    private double bustOffsetZMin = -4.0;
    private double bustOffsetZMax = 4.0;
    private double bounceMultiplierMax = 3.0;
    private double floppyMultiplierMax = 3.0;
    private double voicePitchMin = 0.5;
    private double voicePitchMax = 2.0;
    private boolean scalePastLimit = true;

    public static synchronized SurgeryConfig getInstance() {
        if (instance == null) instance = load();
        return instance;
    }

    private static SurgeryConfig load() {
        SurgeryConfig config = new SurgeryConfig();
        try {
            if (Files.isRegularFile(FILE)) {
                JsonObject json = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
                config.bustSizeMax = number(json, "bustSizeMax", config.bustSizeMax);
                config.bustOffsetXMin = number(json, "bustOffsetXMin", config.bustOffsetXMin);
                config.bustOffsetXMax = number(json, "bustOffsetXMax", config.bustOffsetXMax);
                config.bustOffsetYMin = number(json, "bustOffsetYMin", config.bustOffsetYMin);
                config.bustOffsetYMax = number(json, "bustOffsetYMax", config.bustOffsetYMax);
                config.bustOffsetZMin = number(json, "bustOffsetZMin", config.bustOffsetZMin);
                config.bustOffsetZMax = number(json, "bustOffsetZMax", config.bustOffsetZMax);
                config.bounceMultiplierMax = number(json, "bounceMultiplierMax", config.bounceMultiplierMax);
                config.floppyMultiplierMax = number(json, "floppyMultiplierMax", config.floppyMultiplierMax);
                config.voicePitchMin = number(json, "voicePitchMin", config.voicePitchMin);
                config.voicePitchMax = number(json, "voicePitchMax", config.voicePitchMax);
                if (json.has("scalePastLimit")) config.scalePastLimit = json.get("scalePastLimit").getAsBoolean();
            } else {
                config.save();
            }
        } catch (Exception error) {
            System.err.println("[wildfireoverlimits] Could not read " + FILE + ": " + error);
            config.save();
        }
        config.validate();
        return config;
    }

    private static double number(JsonObject json, String key, double fallback) {
        return json.has(key) && json.get(key).isJsonPrimitive()
            ? json.get(key).getAsDouble() : fallback;
    }

    private void validate() {
        bustSizeMax = bounded(bustSizeMax, 0.1, 100.0, 4.0);
        bustOffsetXMin = bounded(bustOffsetXMin, -100.0, 100.0, -4.0);
        bustOffsetXMax = bounded(bustOffsetXMax, bustOffsetXMin, 100.0, 4.0);
        bustOffsetYMin = bounded(bustOffsetYMin, -100.0, 100.0, -4.0);
        bustOffsetYMax = bounded(bustOffsetYMax, bustOffsetYMin, 100.0, 4.0);
        bustOffsetZMin = bounded(bustOffsetZMin, -100.0, 100.0, -4.0);
        bustOffsetZMax = bounded(bustOffsetZMax, bustOffsetZMin, 100.0, 4.0);
        bounceMultiplierMax = bounded(bounceMultiplierMax, 0.0, 100.0, 3.0);
        floppyMultiplierMax = bounded(floppyMultiplierMax, 0.25, 100.0, 3.0);
        voicePitchMin = bounded(voicePitchMin, 0.01, 10.0, 0.5);
        voicePitchMax = bounded(voicePitchMax, voicePitchMin, 10.0, 2.0);
    }

    private static double bounded(double value, double min, double max, double fallback) {
        return Double.isFinite(value) ? Math.max(min, Math.min(max, value)) : fallback;
    }

    public synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException error) {
            System.err.println("[wildfireoverlimits] Could not save " + FILE + ": " + error);
        }
    }

    public double getBustSizeMax() { return bustSizeMax; }
    public double getBustOffsetXMin() { return bustOffsetXMin; }
    public double getBustOffsetXMax() { return bustOffsetXMax; }
    public double getBustOffsetYMin() { return bustOffsetYMin; }
    public double getBustOffsetYMax() { return bustOffsetYMax; }
    public double getBustOffsetZMin() { return bustOffsetZMin; }
    public double getBustOffsetZMax() { return bustOffsetZMax; }
    public double getBounceMultiplierMax() { return bounceMultiplierMax; }
    public double getFloppyMultiplierMax() { return floppyMultiplierMax; }
    public double getVoicePitchMin() { return voicePitchMin; }
    public double getVoicePitchMax() { return voicePitchMax; }
    public boolean isScalePastLimit() { return scalePastLimit; }
    public void setScalePastLimit(boolean value) { scalePastLimit = value; save(); }
}
