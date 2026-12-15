package com.wildfire.mixin;

import com.wildfire.main.render.GenderBreastRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Hooks the inherited 1.17.1 render method where it is actually declared. */
@Mixin(LivingEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void wildfire$renderBreastMesh(LivingEntity entity, float yaw, float tickDelta,
                                           MatrixStack matrices, VertexConsumerProvider consumers,
                                           int light, CallbackInfo ci) {
        if (!(entity instanceof AbstractClientPlayerEntity) || !((Object) this instanceof PlayerEntityRenderer)) return;
        AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) entity;
        PlayerEntityRenderer renderer = (PlayerEntityRenderer) (Object) this;
        @SuppressWarnings("unchecked")
        PlayerEntityModel<AbstractClientPlayerEntity> model =
            (PlayerEntityModel<AbstractClientPlayerEntity>) renderer.getModel();
        GenderBreastRenderer.render(player, model, matrices, consumers, light, tickDelta);
    }
}
