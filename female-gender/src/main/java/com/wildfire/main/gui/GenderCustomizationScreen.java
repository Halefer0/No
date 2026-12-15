package com.wildfire.main.gui;

import com.wildfire.main.config.PlayerGenderConfig;
import com.wildfire.main.config.WildfireGenderSettings;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * 1.17.1 port of Wildfire's original three-tab customization screen.
 * The original background and tab artwork are retained; only the Minecraft
 * widget/render APIs are adapted to 1.17.1.
 */
public final class GenderCustomizationScreen extends Screen {
    private static final Identifier BG_FEMALE = new Identifier("wildfire_gender", "textures/gui/breast_customization.png");
    private static final Identifier BG_OTHER = new Identifier("wildfire_gender", "textures/gui/breast_customization_other.png");
    private static final Identifier TAB_CUSTOM = new Identifier("wildfire_gender", "textures/gui/tabs/breast_customization_tab.png");
    private static final Identifier TAB_PHYSICS = new Identifier("wildfire_gender", "textures/gui/tabs/breast_physics_tab.png");
    private static final Identifier TAB_MISC = new Identifier("wildfire_gender", "textures/gui/tabs/miscellaneous_tab.png");

    private enum Tab { CUSTOMIZATION, PHYSICS, MISC }
    private Tab currentTab = Tab.CUSTOMIZATION;
    private final Screen parent;
    private final PlayerGenderConfig config;

    public GenderCustomizationScreen(Screen parent, PlayerGenderConfig config) {
        this(parent, config, Tab.CUSTOMIZATION);
    }

    private GenderCustomizationScreen(Screen parent, PlayerGenderConfig config, Tab initialTab) {
        super(new LiteralText("Appearance Settings"));
        this.parent = parent;
        this.config = config;
        this.currentTab = initialTab;
    }

    @Override
    protected void init() {
        super.init();
        clearChildren();
        final int center = width / 2;
        final int y = height / 2 - 11;
        final int tabY = y - 52;

        addTab("Customization", center - 130, tabY, currentTab != Tab.CUSTOMIZATION, Tab.CUSTOMIZATION);
        addTab("Physics", center - 42, tabY, currentTab != Tab.PHYSICS, Tab.PHYSICS);
        addTab("Misc", center + 46, tabY, currentTab != Tab.MISC, Tab.MISC);

        final int contentY = y - 3 - 21;
        switch (currentTab) {
            case CUSTOMIZATION: initCustomization(center, contentY); break;
            case PHYSICS: initPhysics(center, contentY); break;
            case MISC: initMisc(center, contentY); break;
        }
    }

    private void addTab(String label, int x, int y, boolean active, Tab tab) {
        ButtonWidget button = new ButtonWidget(x, y, 84, 12, new LiteralText(label), b -> {
            if (client != null) client.setScreen(new GenderCustomizationScreen(parent, config, tab));
        });
        // Selected tab is disabled, matching the original tab strip behavior.
        button.active = active;
        addDrawableChild(button);
    }

    private void initCustomization(int center, int y) {
        final int x = center - 36;
        final int half = 81;
        addSlider("Bust size", config.bustSize, 0, WildfireGenderSettings.BUST_SIZE.getMax(),
                v -> config.bustSize = v, x, y - 2, 166, 20);
        addSlider("Separation", config.offsetX, (float) WildfireGenderSettings.OFFSET_X.getMin(),
                (float) WildfireGenderSettings.OFFSET_X.getMax(), v -> config.offsetX = v, x, y + 22, half, 20);
        addSlider("Height", config.offsetY, (float) WildfireGenderSettings.OFFSET_Y.getMin(),
                (float) WildfireGenderSettings.OFFSET_Y.getMax(), v -> config.offsetY = v, x + half + 4, y + 22, half, 20);
        addSlider("Depth", config.offsetZ, (float) WildfireGenderSettings.OFFSET_Z.getMin(),
                (float) WildfireGenderSettings.OFFSET_Z.getMax(), v -> config.offsetZ = v, x, y + 46, half, 20);
        addSlider("Cleavage", config.cleavage, 0, 1, v -> config.cleavage = v, x + half + 4, y + 46, half, 20);
        addDrawableChild(new ButtonWidget(x + 23, height / 2 + 43, 120, 15,
                new LiteralText("UV Editor"), b -> {}));
    }

    private void initPhysics(int center, int y) {
        final int x = center - 36;
        final int half = 81;
        addToggle("Breast physics", config.breastPhysics, x, y - 2, 166, 20,
                v -> config.breastPhysics = v);
        addToggle("Uniboob", config.uniboob, x, y + 22, 166, 20,
                v -> config.uniboob = v);
        addSlider("Bounce", config.bounceMultiplier, 0, WildfireGenderSettings.BOUNCE.getMax(),
                v -> config.bounceMultiplier = v, x, y + 46, half, 20);
        addSlider("Floppiness", config.floppyMultiplier, 0.25f, WildfireGenderSettings.FLOPPY.getMax(),
                v -> config.floppyMultiplier = v, x + half + 4, y + 46, half, 20);
        addDrawableChild(new ButtonWidget(center - 130, height / 2 + 65, 80, 15,
                new LiteralText("Jump"), b -> {}));
    }

    private void initMisc(int center, int y) {
        final int x = center - 36;
        addToggle("Hurt sounds", config.hurtSounds, x, y - 2, 166, 20,
                v -> config.hurtSounds = v);
        addSlider("Voice pitch", config.voicePitch, (float) WildfireGenderSettings.VOICE_PITCH.getMin(),
                (float) WildfireGenderSettings.VOICE_PITCH.getMax(), v -> config.voicePitch = v, x, y + 22, 81, 20);
        addToggle("Hide in armor", !config.showInArmor, x, y + 46, 166, 20,
                v -> config.showInArmor = !v);
        addDrawableChild(new ButtonWidget(x, y + 70, 166, 20,
                new LiteralText("Gender: " + genderName(config.gender)), b -> {
            config.gender = (config.gender + 1) % 3;
            b.setMessage(new LiteralText("Gender: " + genderName(config.gender)));
        }));
    }

    private void addToggle(String label, boolean initial, int x, int y, int w, int h, Consumer<Boolean> changed) {
        final boolean[] state = { initial };
        addDrawableChild(new ButtonWidget(x, y, w, h,
                new LiteralText(label + ": " + (state[0] ? "Enabled" : "Disabled")), b -> {
            state[0] = !state[0];
            changed.accept(state[0]);
            b.setMessage(new LiteralText(label + ": " + (state[0] ? "Enabled" : "Disabled")));
        }));
    }

    private void addSlider(String label, float current, float min, float max,
                           Consumer<Float> changed, int x, int y, int w, int h) {
        float safeMax = Math.max(min + 0.0001f, max);
        double normalized = Math.max(0, Math.min(1, (current - min) / (safeMax - min)));
        addDrawableChild(new ValueSlider(x, y, w, h, label, normalized, min, safeMax, changed));
    }

    private static String genderName(int value) {
        return value == 1 ? "Male" : value == 2 ? "Other" : "Female";
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        int center = width / 2;
        Identifier body = config.gender == 2 ? BG_OTHER : BG_FEMALE;
        client.getTextureManager().bindTexture(body);
        drawTexture(matrices, center - 136, height / 2 - 69, 0, 0, 272, 130, 512, 512);
        Identifier tab = currentTab == Tab.CUSTOMIZATION ? TAB_CUSTOM :
                currentTab == Tab.PHYSICS ? TAB_PHYSICS : TAB_MISC;
        int tabHeight = currentTab == Tab.CUSTOMIZATION ? 80 : currentTab == Tab.PHYSICS ? 104 : 128;
        client.getTextureManager().bindTexture(tab);
        drawTexture(matrices, center - 42, height / 2 - 43, 0, 0, 178, tabHeight, 512, 512);
        drawCenteredText(matrices, textRenderer, title, center, height / 2 - 82, 0xFFFFFF);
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
        ValueSlider(int x, int y, int width, int height, String label, double value,
                    float min, float max, Consumer<Float> changed) {
            super(x, y, width, height, new LiteralText(label), value);
            this.label = label; this.min = min; this.max = max; this.changed = changed;
            updateMessage();
        }
        @Override protected void updateMessage() {
            float v = min + (float) value * (max - min);
            setMessage(new LiteralText(label + ": " + String.format(Locale.ROOT, "%.2f", v)));
        }
        @Override protected void applyValue() {
            changed.accept(min + (float) value * (max - min));
        }
    }
}
