package gay.ehuh.wildfireoverlimits.mixin;

import com.wildfire.main.config.Configuration;
import com.wildfire.main.config.FloatConfigKey;
import gay.ehuh.wildfireoverlimits.config.ModConfigManager;
import gay.ehuh.wildfireoverlimits.config.SurgeryConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces Female Gender Mod 3.0.1's slider ranges after its defaults initialize. */
@Mixin(value = Configuration.class, remap = false)
public abstract class ConfigurationLimitMixin {
    @Shadow @Final @Mutable public static FloatConfigKey BUST_SIZE;
    @Shadow @Final @Mutable public static FloatConfigKey BREASTS_OFFSET_X;
    @Shadow @Final @Mutable public static FloatConfigKey BREASTS_OFFSET_Y;
    @Shadow @Final @Mutable public static FloatConfigKey BREASTS_OFFSET_Z;
    @Shadow @Final @Mutable public static FloatConfigKey BOUNCE_MULTIPLIER;
    @Shadow @Final @Mutable public static FloatConfigKey FLOPPY_MULTIPLIER;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void wildfireoverlimits$replaceLimits(CallbackInfo ci) {
        if (!ModConfigManager.getConfig().isEnabled()) return;
        SurgeryConfig c = SurgeryConfig.getInstance();
        BUST_SIZE = new FloatConfigKey("bust_size", 0.6F, 0.0F, (float) c.getBustSizeMax());
        BREASTS_OFFSET_X = new FloatConfigKey("breasts_xOffset", 0.0F, (float) c.getBustOffsetXMin(), (float) c.getBustOffsetXMax());
        BREASTS_OFFSET_Y = new FloatConfigKey("breasts_yOffset", 0.0F, (float) c.getBustOffsetYMin(), (float) c.getBustOffsetYMax());
        BREASTS_OFFSET_Z = new FloatConfigKey("breasts_zOffset", 0.0F, (float) c.getBustOffsetZMin(), (float) c.getBustOffsetZMax());
        BOUNCE_MULTIPLIER = new FloatConfigKey("bounce_multiplier", 0.34F, 0.0F, (float) c.getBounceMultiplierMax());
        FLOPPY_MULTIPLIER = new FloatConfigKey("floppy_multiplier", 0.75F, 0.25F, (float) c.getFloppyMultiplierMax());
    }
}
