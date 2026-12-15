package gay.ehuh.wildfireoverlimits;

import gay.ehuh.wildfireoverlimits.config.ModConfigManager;
import gay.ehuh.wildfireoverlimits.config.SurgeryConfig;
import net.fabricmc.api.ClientModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class WildfireOverlimits implements ClientModInitializer {
    public static final String MOD_ID = "wildfireoverlimits";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ModConfigManager.load();
        if (!ModConfigManager.getConfig().isEnabled()) {
            LOGGER.info("Over The Limits is disabled by config.");
            return;
        }
        SurgeryConfig.getInstance();
        LOGGER.info("Over The Limits 1.1.8 compatibility layer loaded for Female Gender Mod 3.0.1 / Minecraft 1.20.1.");
    }
}
