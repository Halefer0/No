package com.wildfire.main.config;

/**
 * Stable 1.17.1 settings contract used by the core mod and the Over The
 * Limits companion. Renderer/UI code will consume these settings directly.
 */
public final class WildfireGenderSettings {
    public static final FloatSetting BUST_SIZE = new FloatSetting("bust_size", 0.6f, 0.0f, 0.8f);
    public static final FloatSetting OFFSET_X = new FloatSetting("breasts_xOffset", 0.0f, -1.0f, 1.0f);
    public static final FloatSetting OFFSET_Y = new FloatSetting("breasts_yOffset", 0.0f, -1.0f, 1.0f);
    public static final FloatSetting OFFSET_Z = new FloatSetting("breasts_zOffset", 0.0f, -1.0f, 0.0f);
    public static final FloatSetting CLEAVAGE = new FloatSetting("breasts_cleavage", 0.0f, 0.0f, 0.1f);
    public static final FloatSetting VOICE_PITCH = new FloatSetting("voice_pitch", 1.0f, 0.8f, 1.2f);
    public static final FloatSetting BOUNCE = new FloatSetting("bounce_multiplier", 0.333f, 0.0f, 0.5f);
    public static final FloatSetting FLOPPY = new FloatSetting("floppy_multiplier", 0.75f, 0.25f, 1.0f);

    private WildfireGenderSettings() {}

    public static void applyExtendedLimits(double bustMax,
            double xMin, double xMax, double yMin, double yMax, double zMin, double zMax,
            double bounceMax, double floppyMax, double voiceMin, double voiceMax) {
        BUST_SIZE.setRange(0.0f, (float) bustMax);
        OFFSET_X.setRange((float) xMin, (float) xMax);
        OFFSET_Y.setRange((float) yMin, (float) yMax);
        OFFSET_Z.setRange((float) zMin, (float) zMax);
        BOUNCE.setRange(0.0f, (float) bounceMax);
        FLOPPY.setRange(0.25f, (float) floppyMax);
        VOICE_PITCH.setRange((float) voiceMin, (float) voiceMax);
    }

    public static final class FloatSetting {
        private final String key;
        private final float defaultValue;
        private float min;
        private float max;
        private float value;

        private FloatSetting(String key, float defaultValue, float min, float max) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.min = min;
            this.max = max;
            this.value = clamp(defaultValue);
        }

        public synchronized void setRange(float min, float max) {
            if (!Float.isFinite(min) || !Float.isFinite(max) || min > max) return;
            this.min = min;
            this.max = max;
            this.value = clamp(value);
        }

        public synchronized void set(float value) {
            if (Float.isFinite(value)) this.value = clamp(value);
        }

        private float clamp(float input) { return Math.max(min, Math.min(max, input)); }
        public String getKey() { return key; }
        public float getDefaultValue() { return defaultValue; }
        public synchronized float getMin() { return min; }
        public synchronized float getMax() { return max; }
        public synchronized float get() { return value; }
    }
}
