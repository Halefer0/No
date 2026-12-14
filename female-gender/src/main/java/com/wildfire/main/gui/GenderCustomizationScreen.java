package com.wildfire.main.gui;

import com.wildfire.main.config.PlayerGenderConfig;
import com.wildfire.main.config.WildfireGenderSettings;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.function.Consumer;

/** Lightweight native 1.17.1 settings screen; values persist per player. */
public final class GenderCustomizationScreen extends Screen {
    private final Screen parent;
    private final PlayerGenderConfig config;
    private int left;
    private int top;

    public GenderCustomizationScreen(Screen parent, PlayerGenderConfig config) {
        super(new LiteralText("Female Gender Mod"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        super.init();
        left = width / 2 - 155;
        top = Math.max(28, height / 2 - 92);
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
        addDrawableChild(new ButtonWidget(left, buttonY, 150, 20,
            new LiteralText("Gender: " + genderName(config.gender)),
            button -> {
                config.gender = (config.gender + 1) % 3;
                button.setMessage(new LiteralText("Gender: " + genderName(config.gender)));
            }));
        addDrawableChild(new ButtonWidget(left + 160, buttonY, 150, 20,
            new LiteralText("Physics: " + (config.breastPhysics ? "On" : "Off")),
            button -> {
                config.breastPhysics = !config.breastPhysics;
                button.setMessage(new LiteralText("Physics: " + (config.breastPhysics ? "On" : "Off")));
            }));
        addDrawableChild(new ButtonWidget(left, buttonY + 23, 150, 20,
            new LiteralText("Show in armor: " + (config.showInArmor ? "On" : "Off")),
            button -> {
                config.showInArmor = !config.showInArmor;
                button.setMessage(new LiteralText("Show in armor: " + (config.showInArmor ? "On" : "Off")));
            }));
        addDrawableChild(new ButtonWidget(left + 160, buttonY + 23, 150, 20,
            new LiteralText("Save and close"), button -> close()));
    }

    private void addSlider(String label, float current, float min, float max, Consumer<Float> changed, int row) {
        float safeMax = Math.max(min + 0.0001f, max);
        double normalized = Math.max(0, Math.min(1, (current - min) / (safeMax - min)));
        addDrawableChild(new ValueSlider(left, top + row * 22, 310, 20, label, normalized, min, safeMax, changed));
    }

    private static String genderName(int gender) {
        return gender == 1 ? "Male" : gender == 2 ? "Other" : "Female";
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, 10, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        config.save();
        WildfireGenderSettings.BUST_SIZE.set(config.bustSize);
        WildfireGenderSettings.OFFSET_X.set(config.offsetX);
        WildfireGenderSettings.OFFSET_Y.set(config.offsetY);
        WildfireGenderSettings.OFFSET_Z.set(config.offsetZ);
        WildfireGenderSettings.CLEAVAGE.set(config.cleavage);
        WildfireGenderSettings.VOICE_PITCH.set(config.voicePitch);
        WildfireGenderSettings.BOUNCE.set(config.bounceMultiplier);
        WildfireGenderSettings.FLOPPY.set(config.floppyMultiplier);
        if (client != null) client.setScreen(parent);
    }

    private static final class ValueSlider extends SliderWidget {
        private final String label;
        private final float min;
        private final float max;
        private final Consumer<Float> changed;

        private ValueSlider(int x, int y, int width, int height, String label, double value,
                            float min, float max, Consumer<Float> changed) {
            super(x, y, width, height, new LiteralText(label), value);
            this.label = label;
            this.min = min;
            this.max = max;
            this.changed = changed;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            float value = (float) (min + this.value * (max - min));
            setMessage(new LiteralText(label + ": " + String.format(java.util.Locale.ROOT, "%.2f", value)));
        }

        @Override
        protected void applyValue() {
            changed.accept((float) (min + this.value * (max - min)));
        }
    }
}
