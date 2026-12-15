package com.wildfire.main.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Per-player settings persisted in config/FemaleGenderMod/<uuid>.json. */
public final class PlayerGenderConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final ConcurrentMap<UUID, PlayerGenderConfig> CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentMap<UUID, PlayerGenderConfig> RENDER_DEFAULTS = new ConcurrentHashMap<>();
    private static final Path DIRECTORY = FabricLoader.getInstance().getConfigDir().resolve("FemaleGenderMod");
    private final UUID playerId;

    public float bustSize = 0.6f, offsetX = 0.0f, offsetY = -0.2f, offsetZ = 0.0f;
    public float cleavage = 0.05f, voicePitch = 1.0f, bounceMultiplier = 0.3328767f, floppyMultiplier = 0.75f;
    public boolean breastPhysics = true, showInArmor = true, uniboob = false, hurtSounds = true;
    public int gender = 0;

    public PlayerGenderConfig(UUID playerId) { this.playerId = playerId; }

    public static PlayerGenderConfig getForRender(UUID playerId) {
        PlayerGenderConfig cached = CACHE.get(playerId);
        return cached != null ? cached : RENDER_DEFAULTS.computeIfAbsent(playerId, PlayerGenderConfig::new);
    }

    public static void applyNetworkSnapshot(com.wildfire.main.network.PlayerGenderSnapshot snapshot) {
        PlayerGenderConfig config = CACHE.computeIfAbsent(snapshot.playerId, PlayerGenderConfig::new);
        config.gender = snapshot.gender;
        config.bustSize = snapshot.bustSize;
        config.offsetX = snapshot.offsetX;
        config.offsetY = snapshot.offsetY;
        config.offsetZ = snapshot.offsetZ;
        config.cleavage = snapshot.cleavage;
        config.voicePitch = snapshot.voicePitch;
        config.bounceMultiplier = snapshot.bounceMultiplier;
        config.floppyMultiplier = snapshot.floppyMultiplier;
        config.breastPhysics = snapshot.breastPhysics;
        config.showInArmor = snapshot.showInArmor;
        config.uniboob = snapshot.uniboob;
        config.hurtSounds = snapshot.hurtSounds;
        config.validate();
        RENDER_DEFAULTS.remove(snapshot.playerId);
    }

    public static void clearCache() { CACHE.clear(); RENDER_DEFAULTS.clear(); }

    public static PlayerGenderConfig load(UUID playerId) {
        PlayerGenderConfig cached = CACHE.get(playerId);
        if (cached != null) return cached;
        PlayerGenderConfig config = new PlayerGenderConfig(playerId);
        Path file = DIRECTORY.resolve(playerId + ".json");
        if (!Files.isRegularFile(file)) {
            config.validate();
            config.clampToSettings();
            OverLimitsBridge.loadOverrides(config);
            config.validate();
            CACHE.put(playerId, config);
            RENDER_DEFAULTS.remove(playerId);
            config.save();
            return config;
        }
        try {
            JsonObject json = new JsonParser().parse(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            config.bustSize = number(json, "bust_size", config.bustSize);
            config.offsetX = number(json, "breasts_xOffset", config.offsetX);
            config.offsetY = number(json, "breasts_yOffset", config.offsetY);
            config.offsetZ = number(json, "breasts_zOffset", config.offsetZ);
            config.cleavage = number(json, "breasts_cleavage", config.cleavage);
            config.voicePitch = number(json, "voice_pitch", config.voicePitch);
            config.bounceMultiplier = number(json, "bounce_multiplier", config.bounceMultiplier);
            config.floppyMultiplier = number(json, "floppy_multiplier", config.floppyMultiplier);
            config.breastPhysics = bool(json, "breast_physics", config.breastPhysics);
            config.showInArmor = bool(json, "show_in_armor", config.showInArmor);
            config.uniboob = bool(json, "breasts_uniboob", config.uniboob);
            config.hurtSounds = bool(json, "hurt_sounds", config.hurtSounds);
            config.gender = integer(json, "gender", config.gender);
        } catch (Exception error) {
            System.err.println("[wildfire_gender] Could not load player settings: " + error);
        }
        config.validate();
        config.clampToSettings();
        OverLimitsBridge.loadOverrides(config);
        config.validate();
        CACHE.put(playerId, config);
        RENDER_DEFAULTS.remove(playerId);
        return config;
    }

    private static float number(JsonObject json, String key, float fallback) {
        return json.has(key) && json.get(key).isJsonPrimitive() ? json.get(key).getAsFloat() : fallback;
    }
    private static boolean bool(JsonObject json, String key, boolean fallback) {
        return json.has(key) ? json.get(key).getAsBoolean() : fallback;
    }
    private static int integer(JsonObject json, String key, int fallback) {
        return json.has(key) ? json.get(key).getAsInt() : fallback;
    }
    private static float clamp(float value, float min, float max) {
        return Float.isFinite(value) ? Math.max(min, Math.min(max, value)) : min;
    }

    public void validate() {
        bustSize = clamp(bustSize, 0, 100);
        offsetX = clamp(offsetX, -100, 100); offsetY = clamp(offsetY, -100, 100); offsetZ = clamp(offsetZ, -100, 100);
        cleavage = clamp(cleavage, 0, 1); voicePitch = clamp(voicePitch, 0.01f, 10);
        bounceMultiplier = clamp(bounceMultiplier, 0, 100); floppyMultiplier = clamp(floppyMultiplier, 0.25f, 100);
        if (gender < 0 || gender > 2) gender = 0;
    }

    public UUID getPlayerId() { return playerId; }

    private void clampToSettings() {
        bustSize = clampToRange(bustSize, WildfireGenderSettings.BUST_SIZE);
        offsetX = clampToRange(offsetX, WildfireGenderSettings.OFFSET_X);
        offsetY = clampToRange(offsetY, WildfireGenderSettings.OFFSET_Y);
        offsetZ = clampToRange(offsetZ, WildfireGenderSettings.OFFSET_Z);
        cleavage = clampToRange(cleavage, WildfireGenderSettings.CLEAVAGE);
        voicePitch = clampToRange(voicePitch, WildfireGenderSettings.VOICE_PITCH);
        bounceMultiplier = clampToRange(bounceMultiplier, WildfireGenderSettings.BOUNCE);
        floppyMultiplier = clampToRange(floppyMultiplier, WildfireGenderSettings.FLOPPY);
    }

    private static float clampToRange(float value, WildfireGenderSettings.FloatSetting setting) {
        return Math.max(setting.getMin(), Math.min(setting.getMax(), value));
    }

    public void applyToSettings() {
        WildfireGenderSettings.BUST_SIZE.set(bustSize);
        WildfireGenderSettings.OFFSET_X.set(offsetX);
        WildfireGenderSettings.OFFSET_Y.set(offsetY);
        WildfireGenderSettings.OFFSET_Z.set(offsetZ);
        WildfireGenderSettings.CLEAVAGE.set(cleavage);
        WildfireGenderSettings.VOICE_PITCH.set(voicePitch);
        WildfireGenderSettings.BOUNCE.set(bounceMultiplier);
        WildfireGenderSettings.FLOPPY.set(floppyMultiplier);
    }

    public void save() {
        validate();
        JsonObject json = new JsonObject();
        json.addProperty("gender", gender); json.addProperty("bust_size", bustSize);
        json.addProperty("hurt_sounds", hurtSounds); json.addProperty("voice_pitch", voicePitch);
        json.addProperty("breasts_xOffset", offsetX); json.addProperty("breasts_yOffset", offsetY);
        json.addProperty("breasts_zOffset", offsetZ); json.addProperty("breasts_uniboob", uniboob);
        json.addProperty("breasts_cleavage", cleavage); json.addProperty("breast_physics", breastPhysics);
        json.addProperty("show_in_armor", showInArmor); json.addProperty("bounce_multiplier", bounceMultiplier);
        json.addProperty("floppy_multiplier", floppyMultiplier);
        try {
            Files.createDirectories(DIRECTORY);
            Files.writeString(DIRECTORY.resolve(playerId + ".json"), GSON.toJson(json), StandardCharsets.UTF_8);
        } catch (IOException error) {
            System.err.println("[wildfire_gender] Could not save player settings: " + error);
        }
        CACHE.put(playerId, this);
        OverLimitsBridge.saveOverrides(this);
    }
}
