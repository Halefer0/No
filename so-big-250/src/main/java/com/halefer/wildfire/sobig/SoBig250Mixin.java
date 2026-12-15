package com.halefer.wildfire.sobig;

import com.wildfire.main.config.WildfireGenderSettings;
import com.wildfire.main.gui.GenderCustomizationScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the 250% limit to the current Female Gender Mod slider. */
@Mixin(GenderCustomizationScreen.class)
public abstract class SoBig250Mixin {
    @Inject(method = "init", at = @At("HEAD"))
    private void soBig250$setBustMaximum(CallbackInfo callback) {
        WildfireGenderSettings.BUST_SIZE.setRange(0.0f, 2.5f);
    }
}
