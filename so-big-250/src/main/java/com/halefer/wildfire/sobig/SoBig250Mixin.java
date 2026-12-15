package com.halefer.wildfire.sobig;

import com.wildfire.main.config.PlayerGenderConfig;
import com.wildfire.main.config.WildfireGenderSettings;
import com.wildfire.main.gui.GenderCustomizationScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Enforces the 250% So-Big ceiling in the new 1.17.1 settings and UI.
 * The old port targeted a WildfireSlider constructor that no longer exists.
 */
public final class SoBig250Mixin {
    private SoBig250Mixin() {}

    @Mixin(GenderCustomizationScreen.class)
    public abstract static class CustomizationScreenMixin {
        @Inject(method = "init", at = @At("HEAD"))
        private void soBig250$setBustMaximum(CallbackInfo callback) {
            WildfireGenderSettings.BUST_SIZE.setRange(0.0f, 2.5f);
        }
    }

    @Mixin(PlayerGenderConfig.class)
    public abstract static class PlayerConfigMixin {
        @Inject(method = "validate", at = @At("TAIL"))
        private void soBig250$clampBustSize(CallbackInfo callback) {
            PlayerGenderConfig config = (PlayerGenderConfig) (Object) this;
            config.bustSize = Math.max(0.0f, Math.min(2.5f, config.bustSize));
        }
    }
}
