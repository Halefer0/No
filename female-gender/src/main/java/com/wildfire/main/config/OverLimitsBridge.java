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
    private static final String SURGERY = "gay.ehuh.wildfireoverlimits.config.SurgeryConfig";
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

            float bustMax = limit("getBustSizeMax", 4.0f);
            float xMin = limit("getBustOffsetXMin", -4.0f), xMax = limit("getBustOffsetXMax", 4.0f);
            float yMin = limit("getBustOffsetYMin", -4.0f), yMax = limit("getBustOffsetYMax", 4.0f);
            float zMin = limit("getBustOffsetZMin", -4.0f), zMax = limit("getBustOffsetZMax", 4.0f);
            float bounceMax = limit("getBounceMultiplierMax", 3.0f);
            float floppyMax = limit("getFloppyMultiplierMax", 3.0f);
            float voiceMin = limit("getVoicePitchMin", 0.5f), voiceMax = limit("getVoicePitchMax", 2.0f);

            if (shouldApply(values, "bust_size", 0, bustMax, 0, 0.8f)) config.bustSize = value(values, "bust_size", config.bustSize);
            if (shouldApply(values, "breasts_xOffset", xMin, xMax, -1, 1)) config.offsetX = value(values, "breasts_xOffset", config.offsetX);
            if (shouldApply(values, "breasts_yOffset", yMin, yMax, -1, 1)) config.offsetY = value(values, "breasts_yOffset", config.offsetY);
            if (shouldApply(values, "breasts_zOffset", zMin, zMax, -1, 0)) config.offsetZ = value(values, "breasts_zOffset", config.offsetZ);
            if (shouldApply(values, "breasts_cleavage", 0, 0.1f, 0, 0.1f)) config.cleavage = value(values, "breasts_cleavage", config.cleavage);
            if (shouldApply(values, "voice_pitch", voiceMin, voiceMax, 0.8f, 1.2f)) config.voicePitch = value(values, "voice_pitch", config.voicePitch);
            if (shouldApply(values, "bounce_multiplier", 0, bounceMax, 0, 0.5f)) config.bounceMultiplier = value(values, "bounce_multiplier", config.bounceMultiplier);
            if (shouldApply(values, "floppy_multiplier", 0.25f, floppyMax, 0.25f, 1)) config.floppyMultiplier = value(values, "floppy_multiplier", config.floppyMultiplier);
        } catch (ClassNotFoundException ignored) {
        } catch (Exception error) {
            System.err.println("[wildfire_gender] Could not apply Over The Limits overrides: " + error);
        }
    }

    public static void saveOverrides(PlayerGenderConfig config) {
        if (!isEnabled()) return;
        float bustMax = limit("getBustSizeMax", 4.0f);
        float xMin = limit("getBustOffsetXMin", -4.0f), xMax = limit("getBustOffsetXMax", 4.0f);
        float yMin = limit("getBustOffsetYMin", -4.0f), yMax = limit("getBustOffsetYMax", 4.0f);
        float zMin = limit("getBustOffsetZMin", -4.0f), zMax = limit("getBustOffsetZMax", 4.0f);
        float bounceMax = limit("getBounceMultiplierMax", 3.0f);
        float floppyMax = limit("getFloppyMultiplierMax", 3.0f);
        float voiceMin = limit("getVoicePitchMin", 0.5f), voiceMax = limit("getVoicePitchMax", 2.0f);

        Map<String, Float> values = new LinkedHashMap<>();
        putOutside(values, "bust_size", config.bustSize, 0, bustMax, 0, 0.8f);
        putOutside(values, "breasts_xOffset", config.offsetX, xMin, xMax, -1, 1);
        putOutside(values, "breasts_yOffset", config.offsetY, yMin, yMax, -1, 1);
        putOutside(values, "breasts_zOffset", config.offsetZ, zMin, zMax, -1, 0);
        putOutside(values, "breasts_cleavage", config.cleavage, 0, 0.1f, 0, 0.1f);
        putOutside(values, "voice_pitch", config.voicePitch, voiceMin, voiceMax, 0.8f, 1.2f);
        putOutside(values, "bounce_multiplier", config.bounceMultiplier, 0, bounceMax, 0, 0.5f);
        putOutside(values, "floppy_multiplier", config.floppyMultiplier, 0.25f, floppyMax, 0.25f, 1);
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
                Class<?> surgery = Class.forName(SURGERY);
                Object config = surgery.getMethod("getInstance").invoke(null);
                enabled = Boolean.TRUE.equals(surgery.getMethod("isScalePastLimit").invoke(config));
            } catch (Exception error) {
                enabled = false;
            }
            scalePastLimitCache = enabled;
        }
        return enabled ? Math.max(1.0f, breastSize * 1.1111112f) : 1.0f;
    }

    private static float limit(String getter, float fallback) {
        try {
            Class<?> surgery = Class.forName(SURGERY);
            Object config = surgery.getMethod("getInstance").invoke(null);
            return ((Number) surgery.getMethod(getter).invoke(config)).floatValue();
        } catch (Exception error) {
            return fallback;
        }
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

    private static boolean shouldApply(Map<?, ?> values, String key,
                                       float allowedMin, float allowedMax, float stockMin, float stockMax) {
        Object raw = values.get(key);
        if (!(raw instanceof Number)) return false;
        float value = ((Number) raw).floatValue();
        return Float.isFinite(value) && outside(value, allowedMin, allowedMax, stockMin, stockMax);
    }

    private static boolean outside(float value, float allowedMin, float allowedMax, float stockMin, float stockMax) {
        return value < allowedMin || value > allowedMax || value < stockMin || value > stockMax;
    }

    private static float value(Map<?, ?> values, String key, float fallback) {
        Object raw = values.get(key);
        return raw instanceof Number ? ((Number) raw).floatValue() : fallback;
    }

    private static void putOutside(Map<String, Float> values, String key, float value,
                                   float allowedMin, float allowedMax, float stockMin, float stockMax) {
        if (Float.isFinite(value) && outside(value, allowedMin, allowedMax, stockMin, stockMax)) values.put(key, value);
    }
}
