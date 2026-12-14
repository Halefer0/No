package com.halefer.wildfire.sobig;

import com.wildfire.gui.screen.WildfireBreastCustomizationScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Extends only the bust-size slider's upper bound.
 * Wildfire keeps ownership of the stored value, rendering and physics.
 */
@Mixin(WildfireBreastCustomizationScreen.class)
public abstract class SoBig250Mixin {
    @ModifyArg(
        method = "init",
        at = @At(
            value = "INVOKE",
            target = "Lcom/wildfire/gui/WildfireSlider;<init>(IIIILnet/minecraft/text/Text;DDD)V",
            ordinal = 0
        ),
        index = 6
    )
    private double soBig250$raiseBustMaximum(double originalMaximum) {
        return 2.5D;
    }
}
