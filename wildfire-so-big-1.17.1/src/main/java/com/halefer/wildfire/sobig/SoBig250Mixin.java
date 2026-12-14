package com.halefer.wildfire.sobig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Wildfire 2.8.1 creates the bust slider through its anonymous inner class
 * WildfireBreastCustomizationScreen$1. The screen's init() method invokes
 * that inner-class constructor, not WildfireSlider directly.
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
    private double soBig250$raiseBustMaximum(double originalMaximum) {
        return 2.5D;
    }
}
