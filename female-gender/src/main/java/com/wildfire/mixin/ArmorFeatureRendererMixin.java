package com.wildfire.mixin;

import com.wildfire.main.render.GenderBreastRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the breast mesh to the chest-armor pass using the armor's own texture. */
@Mixin(ArmorFeatureRenderer.class)
public abstract class ArmorFeatureRendererMixin {
    @Shadow private Identifier getArmorTexture(ArmorItem item, boolean legs, String overlay) {
        throw new AssertionError();
    }

    @Inject(method = "renderArmor", at = @At("TAIL"))
    private void wildfire$renderArmorBreasts(MatrixStack matrices, VertexConsumerProvider consumers,
                                              LivingEntity entity, EquipmentSlot slot, int light,
                                              BipedEntityModel<?> model, CallbackInfo ci) {
        if (slot != EquipmentSlot.CHEST || !(entity instanceof PlayerEntity)) return;
        PlayerEntity player = (PlayerEntity) entity;
        if (!player.world.isClient) return;
        ItemStack stack = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!(stack.getItem() instanceof ArmorItem)) return;
        Identifier texture = getArmorTexture((ArmorItem) stack.getItem(), false, null);
        if (player instanceof net.minecraft.client.network.AbstractClientPlayerEntity) {
            GenderBreastRenderer.renderArmor(
                (net.minecraft.client.network.AbstractClientPlayerEntity) player,
                model, matrices, consumers, light, MinecraftClient.getInstance().getTickDelta(), texture
            );
        }
    }
}
