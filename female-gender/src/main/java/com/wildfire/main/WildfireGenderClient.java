package com.wildfire.main;

import com.wildfire.main.config.PlayerGenderConfig;
import com.wildfire.main.gui.GenderCustomizationScreen;
import com.wildfire.main.physics.BreastPhysicsSimulator;
import com.wildfire.main.network.PlayerGenderClientNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class WildfireGenderClient implements ClientModInitializer {
    private static KeyBinding openMenu;
    private static PlayerGenderConfig playerConfig;

    @Override
    public void onInitializeClient() {
        PlayerGenderClientNetworking.register();
        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.wildfire_gender.open_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.wildfire_gender"
        ));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.player != null) {
                playerConfig = PlayerGenderConfig.load(client.player.getUuid());
                playerConfig.applyToSettings();
                PlayerGenderClientNetworking.send(playerConfig);
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> { playerConfig = null; BreastPhysicsSimulator.clear(); PlayerGenderConfig.clearCache(); });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world != null) BreastPhysicsSimulator.tick(client.world);
            while (openMenu.wasPressed()) {
                if (client.player != null) {
                    if (playerConfig == null) {
                        playerConfig = PlayerGenderConfig.load(client.player.getUuid());
                        playerConfig.applyToSettings();
                        PlayerGenderClientNetworking.send(playerConfig);
                    }
                    client.setScreen(new GenderCustomizationScreen(client.currentScreen, playerConfig));
                }
            }
        });
    }
}
