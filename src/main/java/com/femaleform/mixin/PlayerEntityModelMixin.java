package com.femaleform.mixin;

import com.femaleform.config.FormConfig;
import com.femaleform.render.PartRegistry;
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
    @Shadow @Final public ModelPart body;
    @Shadow @Final public ModelPart jacket;
    @Shadow @Final public ModelPart leftLeg;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftPants;
    @Shadow @Final public ModelPart rightPants;

    @Inject(method="setAngles", at=@At("TAIL"))
    private void femaleform$registerParts(LivingEntity entity, float limbAngle, float limbDistance,
            float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        FormConfig c=FormConfig.get();
        if(!c.enabled) {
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
