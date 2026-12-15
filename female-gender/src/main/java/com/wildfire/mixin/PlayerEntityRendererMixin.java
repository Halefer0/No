package com.wildfire.mixin;

import com.wildfire.main.render.GenderBreastRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void wildfire$renderBreastMesh(AbstractClientPlayerEntity player, float yaw, float tickDelta,
                                           MatrixStack matrices, VertexConsumerProvider consumers,
                                           int light, CallbackInfo ci) {
        PlayerEntityRenderer renderer = (PlayerEntityRenderer) (Object) this;
        @SuppressWarnings("unchecked")
        PlayerEntityModel<AbstractClientPlayerEntity> model =
            (PlayerEntityModel<AbstractClientPlayerEntity>) renderer.getModel();
        GenderBreastRenderer.render(player, model, matrices, consumers, light);
    }
}
