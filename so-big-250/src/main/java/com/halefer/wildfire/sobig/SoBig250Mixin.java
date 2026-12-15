package com.halefer.wildfire.sobig;

import com.wildfire.main.config.WildfireGenderSettings;
import com.wildfire.main.gui.GenderCustomizationScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Raises only the bust-size control to 250% in the 1.17.1 port.
 * The new Female Gender Mod builds its sliders from WildfireGenderSettings,
 * rather than the old WildfireSlider constructor used by the 2.8.1 port.
 */
@Mixin(GenderCustomizationScreen.class)
public abstract class SoBig250Mixin {
    @Inject(method = "init", at = @At("HEAD"))
    private void soBig250$setBustMaximum(CallbackInfo callback) {
        WildfireGenderSettings.BUST_SIZE.setRange(0.0f, 2.5f);
    }
}
