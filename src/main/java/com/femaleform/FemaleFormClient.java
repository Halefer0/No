package com.femaleform;

import com.femaleform.config.FormConfig;
import com.femaleform.gui.EditorScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class FemaleFormClient implements ClientModInitializer {
    public static final String MOD_ID = "femaleform";
    private static KeyBinding openEditor;
    @Override
    public void onInitializeClient() {
        FormConfig.load();
        openEditor = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.femaleform.open_editor", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K, "key.category.femaleform.main"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openEditor.wasPressed()) {
                if (client.currentScreen == null) client.openScreen(new EditorScreen());
            }
        });
    }
}
