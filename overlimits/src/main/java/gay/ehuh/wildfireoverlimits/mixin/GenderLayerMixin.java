package gay.ehuh.wildfireoverlimits.mixin;

import com.wildfire.render.GenderLayer;
import gay.ehuh.wildfireoverlimits.config.ModConfigManager;
import gay.ehuh.wildfireoverlimits.config.SurgeryConfig;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * FGM 3.0.1 combines setupTransformations and render into this method.
 * Scale immediately before the breast model is rendered, after all pivot
 * translations and rotations, so enlarging the model does not move its anchor.
 */
@Mixin(value = GenderLayer.class)
public abstract class GenderLayerMixin {
    @Inject(
        method = "renderBreastWithTransforms",
        at = @At(
            value = "INVOKE",
            target = "Lcom/wildfire/render/GenderLayer;renderBreast(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/render/RenderLayer;IIFZ)V",
            shift = At.Shift.BEFORE
        ),
        require = 1
    )
    private void wildfireoverlimits$scaleBreasts(
            AbstractClientPlayerEntity entity,
            ModelPart body,
            ItemStack armorStack,
            MatrixStack matrixStack,
            VertexConsumerProvider vertexConsumerProvider,
            RenderLayer breastRenderType,
            int packedLightIn,
            int combineTex,
            float alpha,
            boolean bounceEnabled,
            float totalX,
            float total,
            float bounceRotation,
            float breastSize,
            float breastOffsetX,
            float breastOffsetY,
            float breastOffsetZ,
            float zOff,
            float outwardAngle,
            boolean uniboob,
            boolean isChestplateOccupied,
            boolean breathingAnimation,
            boolean left,
            CallbackInfo ci
    ) {
        if (!ModConfigManager.getConfig().isEnabled() || !SurgeryConfig.getInstance().isScalePastLimit()) return;
        float scale = Math.max(1.0F, breastSize * 1.1111112F);
        matrixStack.scale(scale, scale, scale);
    }
}
