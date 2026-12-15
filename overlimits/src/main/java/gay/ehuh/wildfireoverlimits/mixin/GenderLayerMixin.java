package gay.ehuh.wildfireoverlimits.mixin;

import com.wildfire.render.BreastSide;
import com.wildfire.render.GenderLayer;
import gay.ehuh.wildfireoverlimits.config.ModConfigManager;
import gay.ehuh.wildfireoverlimits.config.SurgeryConfig;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Extends the rendered scale when the configured size exceeds the stock maximum. */
@Mixin(value = GenderLayer.class, remap = false)
public abstract class GenderLayerMixin {
    @Shadow protected float breastSize;

    @Inject(method = "setupTransformations", at = @At("TAIL"))
    private void wildfireoverlimits$scaleBreasts(LivingEntity entity, ModelPart body,
            MatrixStack matrices, BreastSide side, CallbackInfo ci) {
        if (!ModConfigManager.getConfig().isEnabled() || !SurgeryConfig.getInstance().isScalePastLimit()) return;
        float scale = Math.max(1.0F, breastSize * 1.1111112F);
        matrices.scale(scale, scale, scale);
    }
}
