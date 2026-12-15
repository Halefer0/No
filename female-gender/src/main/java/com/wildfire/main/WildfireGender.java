package com.wildfire.main;

import net.fabricmc.api.ModInitializer;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class WildfireGender implements ModInitializer {
    public static final String MOD_ID = "wildfire_gender";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    public static final SoundEvent FEMALE_HURT = new SoundEvent(new Identifier(MOD_ID, "female_hurt"));

    @Override
    public void onInitialize() {
        Registry.register(Registry.SOUND_EVENT, new Identifier(MOD_ID, "female_hurt"), FEMALE_HURT);
        com.wildfire.main.network.PlayerGenderServerNetworking.register();
        LOGGER.info("Female Gender Mod 5.0.0 compatibility port bootstrap (Minecraft 1.17.1).");
    }
}
