package com.wildfire.main.armor;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Reads the Female Gender armor data-pack JSON format. */
public final class GenderArmorConfig {
    private static final GenderArmorConfig EMPTY = new GenderArmorConfig(false, false, 0.0f, 0.0f);
    private static final Map<Identifier, GenderArmorConfig> CACHE = new ConcurrentHashMap<>();
    private final boolean coversBreasts;
    private final boolean hideBreasts;
    private final float resistance;
    private final float tightness;

    private GenderArmorConfig(boolean coversBreasts, boolean hideBreasts, float resistance, float tightness) {
        this.coversBreasts = coversBreasts;
        this.hideBreasts = hideBreasts;
        this.resistance = clamp(resistance, 0, 1);
        this.tightness = clamp(tightness, 0, 1);
    }

    public boolean coversBreasts() { return coversBreasts; }
    public boolean hideBreasts() { return hideBreasts; }
    public float resistance() { return resistance; }
    public float tightness() { return tightness; }

    public static GenderArmorConfig resolve(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return EMPTY;
        String material;
        if (stack.getItem() == Items.ELYTRA) {
            material = "elytra";
        } else if (stack.getItem() instanceof ArmorItem) {
            material = ((ArmorItem) stack.getItem()).getMaterial().getName();
        } else {
            return EMPTY;
        }
        Identifier id = new Identifier("minecraft", "wildfire_gender_data/" + material + ".json");
        return CACHE.computeIfAbsent(id, GenderArmorConfig::load);
    }

    private static GenderArmorConfig load(Identifier id) {
        try {
            Optional<Resource> optional = MinecraftClient.getInstance().getResourceManager().getResource(id);
            if (!optional.isPresent()) return EMPTY;
            try (InputStream stream = optional.get().getInputStream();
                 InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                JsonObject json = new JsonParser().parse(reader).getAsJsonObject();
                boolean covers = bool(json, "covers_breasts", true);
                boolean hides = bool(json, "hide_breasts", false);
                float resistance = number(json, "resistance", 0.5f);
                float tightness = number(json, "tightness", 0.0f);
                return new GenderArmorConfig(covers, hides, resistance, tightness);
            }
        } catch (Exception error) {
            System.err.println("[wildfire_gender] Could not load armor config " + id + ": " + error);
            return EMPTY;
        }
    }

    private static boolean bool(JsonObject json, String key, boolean fallback) {
        return json.has(key) ? json.get(key).getAsBoolean() : fallback;
    }
    private static float number(JsonObject json, String key, float fallback) {
        return json.has(key) ? json.get(key).getAsFloat() : fallback;
    }
    private static float clamp(float value, float min, float max) {
        return Float.isFinite(value) ? Math.max(min, Math.min(max, value)) : min;
    }
}
