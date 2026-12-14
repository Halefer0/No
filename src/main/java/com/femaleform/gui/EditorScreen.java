package com.femaleform.gui;

import com.femaleform.config.FormConfig;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public final class EditorScreen extends Screen {
    private static final String[] LABELS = {
        "Chest size", "Chest spacing", "Chest height", "Chest depth",
        "Waist", "Waist height", "Hips", "Buttocks size", "Buttocks height", "Buttocks depth"
    };
    public EditorScreen() { super(new LiteralText("Female Form - Body Editor")); }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredText(matrices, textRenderer, title, width / 2, 18, 0xFFFFFF);
        drawCenteredText(matrices, textRenderer,
            new LiteralText("Click a row: left side decreases, right side increases"), width / 2, 34, 0xAAAAAA);
        FormConfig c = FormConfig.get();
        for (int i=0; i<LABELS.length; i++) {
            int y=55+i*17;
            drawTextWithShadow(matrices, textRenderer, new LiteralText(LABELS[i]), width/2-105, y, 0xFFFFFF);
            drawTextWithShadow(matrices, textRenderer, new LiteralText(bar(get(c,i))), width/2+25, y, 0x55FFAA);
        }
        drawCenteredText(matrices, textRenderer, new LiteralText("Body: "+c.enabled+" (B)  |  Chest/Buttocks: "+c.chestButtEnabled+" (N)"), width/2, height-30, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }
    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button==0) {
            int i=((int)y-55)/17;
            if (i>=0 && i<LABELS.length) {
                FormConfig c=FormConfig.get();
                set(c,i,get(c,i)+(x<width/2+25 ? -0.05F : 0.05F));
                FormConfig.save();
                return true;
            }
        }
        return super.mouseClicked(x,y,button);
    }
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode==66) { FormConfig.get().enabled=!FormConfig.get().enabled; FormConfig.save(); return true; }
        if (keyCode==78) { FormConfig.get().chestButtEnabled=!FormConfig.get().chestButtEnabled; FormConfig.save(); return true; }
        return super.keyPressed(keyCode,scanCode,modifiers);
    }
    private static String bar(float v) {
        int n=Math.round(v*10F);
        return String.format(java.util.Locale.ROOT,"[%s%s] %.2f","#".repeat(n),"-".repeat(10-n),v);
    }
    private static float get(FormConfig c,int i) {
        switch(i) {
            case 0:return c.chestSize; case 1:return c.chestSpacing; case 2:return c.chestHeight;
            case 3:return c.chestDepth; case 4:return c.waist; case 5:return c.waistHeight;
            case 6:return c.hips; case 7:return c.buttSize; case 8:return c.buttHeight; default:return c.buttDepth;
        }
    }
    private static void set(FormConfig c,int i,float v) {
        v=Math.max(0F,Math.min(1F,v));
        switch(i) {
            case 0:c.chestSize=v;break; case 1:c.chestSpacing=v;break; case 2:c.chestHeight=v;break;
            case 3:c.chestDepth=v;break; case 4:c.waist=v;break; case 5:c.waistHeight=v;break;
            case 6:c.hips=v;break; case 7:c.buttSize=v;break; case 8:c.buttHeight=v;break; default:c.buttDepth=v;
        }
    }
}
