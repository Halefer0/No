package com.femaleform.mixin;

import com.femaleform.config.FormConfig;
import com.femaleform.render.PartRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerEntityModelMixin {
    // These six overlay parts are declared directly by PlayerEntityModel.
    @Shadow @Final public ModelPart jacket;
    @Shadow @Final public ModelPart leftPants;
    @Shadow @Final public ModelPart rightPants;

    @Inject(method="setAngles", at=@At("TAIL"))
    private void femaleform$registerParts(LivingEntity entity, float limbAngle, float limbDistance,
            float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        // body and leg parts belong to the superclass BipedEntityModel.
        // They must be read through the target instance, not @Shadow'ed here:
        // Mixin @Shadow resolves fields declared on the target class only.
        PlayerEntityModel<?> model = (PlayerEntityModel<?>)(Object)this;
        ModelPart body = model.body;
        ModelPart leftLeg = model.leftLeg;
        ModelPart rightLeg = model.rightLeg;

        FormConfig c=FormConfig.get();
        // Restrict the custom geometry to the locally controlled player.
        if (entity != MinecraftClient.getInstance().player || !c.enabled) {
            PartRegistry.unregister(body); PartRegistry.unregister(jacket);
            PartRegistry.unregister(leftLeg); PartRegistry.unregister(rightLeg);
            PartRegistry.unregister(leftPants); PartRegistry.unregister(rightPants);
            return;
        }
        PartRegistry.register(body,PartRegistry.Kind.BODY);
        PartRegistry.register(jacket,PartRegistry.Kind.JACKET);
        PartRegistry.register(leftLeg,PartRegistry.Kind.LEFT_LEG);
        PartRegistry.register(rightLeg,PartRegistry.Kind.RIGHT_LEG);
        PartRegistry.register(leftPants,PartRegistry.Kind.LEFT_PANTS);
        PartRegistry.register(rightPants,PartRegistry.Kind.RIGHT_PANTS);
    }
}
