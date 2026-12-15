package com.wildfire.main.config;

import net.fabricmc.loader.api.FabricLoader;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Optional bridge to Over The Limits; reflection keeps the core mod standalone. */
public final class OverLimitsBridge {
    private static final String MANAGER = "gay.ehuh.wildfireoverlimits.config.ModConfigManager";
    private static final String STORE = "gay.ehuh.wildfireoverlimits.overrides.LocalOverrideStore";
    private static volatile Boolean enabledCache;
    private static volatile Boolean scalePastLimitCache;
    private OverLimitsBridge() {}

    public static void loadOverrides(PlayerGenderConfig config) {
        if (!isEnabled()) return;
        try {
            Class<?> store = Class.forName(STORE);
            Object raw = store.getMethod("read", UUID.class).invoke(null, config.getPlayerId());
            if (!(raw instanceof Map)) return;
            Map<?, ?> values = (Map<?, ?>) raw;
            config.bustSize = value(values, "bust_size", config.bustSize);
            config.offsetX = value(values, "breasts_xOffset", config.offsetX);
            config.offsetY = value(values, "breasts_yOffset", config.offsetY);
            config.offsetZ = value(values, "breasts_zOffset", config.offsetZ);
            config.cleavage = value(values, "breasts_cleavage", config.cleavage);
            config.voicePitch = value(values, "voice_pitch", config.voicePitch);
            config.bounceMultiplier = value(values, "bounce_multiplier", config.bounceMultiplier);
            config.floppyMultiplier = value(values, "floppy_multiplier", config.floppyMultiplier);
        } catch (ClassNotFoundException ignored) {
        } catch (Exception error) {
            System.err.println("[wildfire_gender] Could not apply Over The Limits overrides: " + error);
        }
    }

    public static void saveOverrides(PlayerGenderConfig config) {
        if (!isEnabled()) return;
        Map<String, Float> values = new LinkedHashMap<>();
        putOutside(values, "bust_size", config.bustSize, 0f, 0.8f);
        putOutside(values, "breasts_xOffset", config.offsetX, -1f, 1f);
        putOutside(values, "breasts_yOffset", config.offsetY, -1f, 1f);
        putOutside(values, "breasts_zOffset", config.offsetZ, -1f, 0f);
        putOutside(values, "breasts_cleavage", config.cleavage, 0f, 0.1f);
        putOutside(values, "voice_pitch", config.voicePitch, 0.8f, 1.2f);
        putOutside(values, "bounce_multiplier", config.bounceMultiplier, 0f, 0.5f);
        putOutside(values, "floppy_multiplier", config.floppyMultiplier, 0.25f, 1f);
        try {
            Class<?> store = Class.forName(STORE);
            store.getMethod("write", UUID.class, Map.class).invoke(null, config.getPlayerId(), values);
        } catch (ClassNotFoundException ignored) {
        } catch (Exception error) {
            System.err.println("[wildfire_gender] Could not save Over The Limits overrides: " + error);
        }
    }

    public static float getScaleFactor(float breastSize) {
        if (!isEnabled()) return 1.0f;
        Boolean enabled = scalePastLimitCache;
        if (enabled == null) {
            try {
                Class<?> surgery = Class.forName("gay.ehuh.wildfireoverlimits.config.SurgeryConfig");
                Object config = surgery.getMethod("getInstance").invoke(null);
                enabled = Boolean.TRUE.equals(surgery.getMethod("isScalePastLimit").invoke(config));
            } catch (Exception error) {
                enabled = false;
            }
            scalePastLimitCache = enabled;
        }
        return enabled ? Math.max(1.0f, breastSize * 1.1111112f) : 1.0f;
    }

    private static boolean isEnabled() {
        Boolean cached = enabledCache;
        if (cached != null) return cached;
        boolean result = false;
        if (FabricLoader.getInstance().isModLoaded("wildfireoverlimits")) {
            try {
                Class<?> manager = Class.forName(MANAGER);
                Object config = manager.getMethod("getConfig").invoke(null);
                Method enabled = config.getClass().getMethod("isEnabled");
                result = Boolean.TRUE.equals(enabled.invoke(config));
            } catch (Exception ignored) {
                result = false;
            }
        }
        enabledCache = result;
        return result;
    }

    private static float value(Map<?, ?> values, String key, float fallback) {
        Object raw = values.get(key);
        return raw instanceof Number ? ((Number) raw).floatValue() : fallback;
    }

    private static void putOutside(Map<String, Float> values, String key, float value, float min, float max) {
        if (Float.isFinite(value) && (value < min || value > max)) values.put(key, value);
    }
}
