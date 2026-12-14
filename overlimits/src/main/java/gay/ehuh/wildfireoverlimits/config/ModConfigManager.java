package gay.ehuh.wildfireoverlimits.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads and writes config/boobaoverlimit/mod_config.json. */
public final class ModConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
        .resolve("boobaoverlimit").resolve("mod_config.json");
    private static ModConfig config;

    private ModConfigManager() {}

    public static synchronized ModConfig getConfig() {
        if (config == null) load();
        return config;
    }

    public static synchronized void load() {
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT) {
            config = new ModConfig();
            return;
        }
        try {
            if (Files.isRegularFile(FILE)) {
                JsonElement parsed = new JsonParser().parse(Files.readString(FILE, StandardCharsets.UTF_8));
                config = parsed.isJsonObject() ? GSON.fromJson(parsed, ModConfig.class) : new ModConfig();
                if (config == null) config = new ModConfig();
            } else {
                config = new ModConfig();
            }
        } catch (Exception error) {
            System.err.println("[wildfireoverlimits] Could not load mod config: " + error);
            config = new ModConfig();
        }
        save();
    }

    public static synchronized void save() {
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT || config == null) return;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(config), StandardCharsets.UTF_8);
        } catch (IOException error) {
            System.err.println("[wildfireoverlimits] Could not save mod config: " + error);
        }
    }
}
