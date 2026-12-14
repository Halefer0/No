package com.femaleform;

import com.femaleform.config.FormConfig;
import com.femaleform.gui.EditorScreen;
import com.femaleform.physics.BodyDynamics;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class FemaleFormClient implements ClientModInitializer {
    public static final String MOD_ID = "femaleform";
    private static KeyBinding openEditor, toggleBody, toggleChestButt;
    @Override
    public void onInitializeClient() {
        FormConfig.load();
        openEditor = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.femaleform.open_editor", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K, "key.category.femaleform.main"));
        toggleBody = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.femaleform.toggle_body", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B, "key.category.femaleform.main"));
        toggleChestButt = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.femaleform.toggle_chest_butt", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_N, "key.category.femaleform.main"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            BodyDynamics.tick(client.player);
            while (toggleBody.wasPressed()) {
                FormConfig.get().enabled = !FormConfig.get().enabled;
                FormConfig.save();
            }
            while (toggleChestButt.wasPressed()) {
                FormConfig.get().chestButtEnabled = !FormConfig.get().chestButtEnabled;
                FormConfig.save();
            }
            while (openEditor.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new EditorScreen());
            }
        });
    }
}
