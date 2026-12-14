package com.halefer.wildfire.sobig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Wildfire 2.8.1 creates the bust slider through its anonymous inner class
 * WildfireBreastCustomizationScreen$1. Its constructor calls the WildfireSlider
 * super-constructor before the anonymous class is fully initialized, so this
 * argument modifier must be static.
 */
@Mixin(targets = "com.wildfire.gui.screen.WildfireBreastCustomizationScreen$1")
public abstract class SoBig250Mixin {
    @ModifyArg(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/wildfire/gui/WildfireSlider;<init>(IIIILnet/minecraft/text/Text;DDD)V"
        ),
        index = 6
    )
    private static double soBig250$raiseBustMaximum(double originalMaximum) {
        return 2.5D;
    }
}
