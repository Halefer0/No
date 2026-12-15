package com.wildfire.main.gui;

import com.wildfire.main.config.PlayerGenderConfig;
import com.wildfire.main.config.WildfireGenderSettings;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import java.util.Locale;
import java.util.function.Consumer;

/** Native Minecraft 1.17.1 customization menu. */
public final class GenderCustomizationScreen extends Screen {
    private final Screen parent;
    private final PlayerGenderConfig config;
    private int left, top;

    public GenderCustomizationScreen(Screen parent, PlayerGenderConfig config) {
        super(new LiteralText("Female Gender Mod"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        super.init();
        left = width / 2 - 155;
        top = Math.max(24, height / 2 - 104);
        int row = 0;
        addSlider("Bust size", config.bustSize, 0, (float) WildfireGenderSettings.BUST_SIZE.getMax(), v -> config.bustSize = v, row++);
        addSlider("Offset X", config.offsetX, (float) WildfireGenderSettings.OFFSET_X.getMin(), (float) WildfireGenderSettings.OFFSET_X.getMax(), v -> config.offsetX = v, row++);
        addSlider("Offset Y", config.offsetY, (float) WildfireGenderSettings.OFFSET_Y.getMin(), (float) WildfireGenderSettings.OFFSET_Y.getMax(), v -> config.offsetY = v, row++);
        addSlider("Offset Z", config.offsetZ, (float) WildfireGenderSettings.OFFSET_Z.getMin(), (float) WildfireGenderSettings.OFFSET_Z.getMax(), v -> config.offsetZ = v, row++);
        addSlider("Cleavage", config.cleavage, 0, 1, v -> config.cleavage = v, row++);
        addSlider("Bounce", config.bounceMultiplier, 0, (float) WildfireGenderSettings.BOUNCE.getMax(), v -> config.bounceMultiplier = v, row++);
        addSlider("Floppiness", config.floppyMultiplier, 0.25f, (float) WildfireGenderSettings.FLOPPY.getMax(), v -> config.floppyMultiplier = v, row++);
        addSlider("Voice pitch", config.voicePitch, (float) WildfireGenderSettings.VOICE_PITCH.getMin(), (float) WildfireGenderSettings.VOICE_PITCH.getMax(), v -> config.voicePitch = v, row++);
        int buttonY = top + 8 * 22 + 4;
        addDrawableChild(new ButtonWidget(left, buttonY, 150, 20, new LiteralText("Gender: " + genderName(config.gender)), button -> {
            config.gender = (config.gender + 1) % 3;
            button.setMessage(new LiteralText("Gender: " + genderName(config.gender)));
        }));
        addDrawableChild(new ButtonWidget(left + 160, buttonY, 150, 20, new LiteralText("Physics: " + onOff(config.breastPhysics)), button -> {
            config.breastPhysics = !config.breastPhysics;
            button.setMessage(new LiteralText("Physics: " + onOff(config.breastPhysics)));
        }));
        addDrawableChild(new ButtonWidget(left, buttonY + 23, 150, 20, new LiteralText("Show in armor: " + onOff(config.showInArmor)), button -> {
            config.showInArmor = !config.showInArmor;
            button.setMessage(new LiteralText("Show in armor: " + onOff(config.showInArmor)));
        }));
        addDrawableChild(new ButtonWidget(left + 160, buttonY + 23, 150, 20, new LiteralText("Save and close"), button -> onClose()));
        addDrawableChild(new ButtonWidget(left, buttonY + 46, 150, 20, new LiteralText("Uniboob: " + onOff(config.uniboob)), button -> {
            config.uniboob = !config.uniboob;
            button.setMessage(new LiteralText("Uniboob: " + onOff(config.uniboob)));
        }));
        addDrawableChild(new ButtonWidget(left + 160, buttonY + 46, 150, 20, new LiteralText("Hurt sounds: " + onOff(config.hurtSounds)), button -> {
            config.hurtSounds = !config.hurtSounds;
            button.setMessage(new LiteralText("Hurt sounds: " + onOff(config.hurtSounds)));
        }));
    }

    private void addSlider(String label, float current, float min, float max, Consumer<Float> changed, int row) {
        float safeMax = Math.max(min + 0.0001f, max);
        double normalized = Math.max(0, Math.min(1, (current - min) / (safeMax - min)));
        addDrawableChild(new ValueSlider(left, top + row * 22, 310, 20, label, normalized, min, safeMax, changed));
    }
    private static String onOff(boolean value) { return value ? "On" : "Off"; }
    private static String genderName(int value) { return value == 1 ? "Male" : value == 2 ? "Other" : "Female"; }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, 10, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        config.save();
        config.applyToSettings();
        com.wildfire.main.network.PlayerGenderClientNetworking.send(config);
        if (client != null) client.setScreen(parent);
    }

    private static final class ValueSlider extends SliderWidget {
        private final String label;
        private final float min, max;
        private final Consumer<Float> changed;
        private ValueSlider(int x, int y, int width, int height, String label, double value,
                            float min, float max, Consumer<Float> changed) {
            super(x, y, width, height, new LiteralText(label), value);
            this.label = label; this.min = min; this.max = max; this.changed = changed;
            updateMessage();
        }
        @Override protected void updateMessage() {
            float v = (float) (min + value * (max - min));
            setMessage(new LiteralText(label + ": " + String.format(Locale.ROOT, "%.2f", v)));
        }
        @Override protected void applyValue() { changed.accept((float) (min + value * (max - min))); }
    }
}
