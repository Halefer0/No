package com.femaleform.gui;

import com.femaleform.config.FormConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class EditorScreen extends Screen {
    private static final String[] LABELS = {
        "Chest size", "Chest spacing", "Chest height", "Chest depth",
        "Waist", "Waist height", "Hips", "Buttocks size", "Buttocks height", "Buttocks depth"
    };

    public EditorScreen() {
        super(Text.literal("Female Form - Body Editor"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Click a row: left side decreases, right side increases"),
                width / 2, 34, 0xAAAAAA);
        FormConfig c = FormConfig.get();
        for (int i = 0; i < LABELS.length; i++) {
            int y = 55 + i * 17;
            context.drawTextWithShadow(textRenderer, LABELS[i], width / 2 - 105, y, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer, bar(get(c, i)), width / 2 + 25, y, 0x55FFAA);
        }
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Body: " + c.enabled + " (B)  |  Chest/Buttocks: " + c.chestButtEnabled + " (N)"),
                width / 2, height - 30, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0) {
            int i = ((int) y - 55) / 17;
            if (i >= 0 && i < LABELS.length) {
                FormConfig c = FormConfig.get();
                set(c, i, get(c, i) + (x < width / 2 + 25 ? -0.05F : 0.05F));
                FormConfig.save();
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    private static String bar(float value) {
        int n = Math.max(0, Math.min(10, Math.round(value / 2.5F * 10F)));
        return String.format(java.util.Locale.ROOT, "[%s%s] %.2f", "#".repeat(n), "-".repeat(10 - n), value);
    }

    private static float get(FormConfig c, int i) {
        switch (i) {
            case 0: return c.chestSize;
            case 1: return c.chestSpacing;
            case 2: return c.chestHeight;
            case 3: return c.chestDepth;
            case 4: return c.waist;
            case 5: return c.waistHeight;
            case 6: return c.hips;
            case 7: return c.buttSize;
            case 8: return c.buttHeight;
            default: return c.buttDepth;
        }
    }

    private static void set(FormConfig c, int i, float value) {
        float max = (i == 0 || i == 7) ? 2.5F : 1F;
        value = Math.max(0F, Math.min(max, value));
        switch (i) {
            case 0: c.chestSize = value; break;
            case 1: c.chestSpacing = value; break;
            case 2: c.chestHeight = value; break;
            case 3: c.chestDepth = value; break;
            case 4: c.waist = value; break;
            case 5: c.waistHeight = value; break;
            case 6: c.hips = value; break;
            case 7: c.buttSize = value; break;
            case 8: c.buttHeight = value; break;
            default: c.buttDepth = value;
        }
    }
}
