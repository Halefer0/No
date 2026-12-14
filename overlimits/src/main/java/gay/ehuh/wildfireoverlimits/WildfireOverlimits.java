package gay.ehuh.wildfireoverlimits;

import net.fabricmc.api.ModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class WildfireOverlimits implements ModInitializer {
    public static final String MOD_ID = "wildfireoverlimits";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Over The Limits 1.1.8 compatibility port bootstrap (Minecraft 1.17.1).");
    }
}
