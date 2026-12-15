package com.halefer.wildfire.sobig;

import com.wildfire.main.config.PlayerGenderConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps loaded and saved values inside the So-Big 250 maximum. */
@Mixin(PlayerGenderConfig.class)
public abstract class SoBig250PlayerConfigMixin {
    @Inject(method = "validate", at = @At("TAIL"))
    private void soBig250$clampBustSize(CallbackInfo callback) {
        PlayerGenderConfig config = (PlayerGenderConfig) (Object) this;
        config.bustSize = Math.max(0.0f, Math.min(2.5f, config.bustSize));
    }
}
