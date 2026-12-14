package com.femaleform.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FormConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("femaleform.json");
    private static FormConfig instance;
    public boolean enabled = true;
    public boolean chestButtEnabled = true;
    public float chestSize = 0.65F, chestSpacing = 0.45F, chestHeight = 0.50F, chestDepth = 0.50F;
    public float waist = 0.35F, waistHeight = 0.50F, hips = 0.55F;
    public float buttSize = 0.45F, buttHeight = 0.50F, buttDepth = 0.45F;

    private FormConfig() {}
    public static FormConfig get() {
        if (instance == null) load();
        return instance;
    }
    public static void load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    instance = GSON.fromJson(reader, FormConfig.class);
                }
            }
        } catch (Exception e) {
            System.err.println("[FemaleForm] Config load failed: " + e.getMessage());
        }
        if (instance == null) instance = new FormConfig();
        instance.sanitize();
        save();
    }
    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(instance == null ? new FormConfig() : instance, writer);
            }
        } catch (Exception e) {
            System.err.println("[FemaleForm] Config save failed: " + e.getMessage());
        }
    }
    private void sanitize() {
        chestSize=clampMassify(chestSize); chestSpacing=clamp(chestSpacing);
        chestHeight=clamp(chestHeight); chestDepth=clamp(chestDepth);
        waist=clamp(waist); waistHeight=clamp(waistHeight); hips=clampMassify(hips);
        buttSize=clampMassify(buttSize); buttHeight=clamp(buttHeight); buttDepth=clamp(buttDepth);
    }
    private static float clampMassify(float v) {\n        return Float.isNaN(v) || Float.isInfinite(v) ? 0F : Math.max(0F, Math.min(2.5F, v));\n    }\n    private static float clamp(float v) {
        return Float.isNaN(v) || Float.isInfinite(v) ? 0F : Math.max(0F, Math.min(1F, v));
    }
}
