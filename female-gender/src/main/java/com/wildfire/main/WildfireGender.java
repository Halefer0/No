package com.wildfire.main;

import net.fabricmc.api.ModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class WildfireGender implements ModInitializer {
    public static final String MOD_ID = "wildfire_gender";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        com.wildfire.main.network.PlayerGenderServerNetworking.register();
        LOGGER.info("Female Gender Mod 5.0.0 compatibility port bootstrap (Minecraft 1.17.1).");
    }
}
