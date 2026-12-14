package com.femaleform.mixin;
import com.femaleform.config.FormConfig;
import com.femaleform.render.RenderTargets;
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
    @Shadow @Final public ModelPart leftLeg;
    @Shadow @Final public ModelPart rightLeg;

    @Inject(method="setAngles", at=@At("TAIL"))
    private void femaleform$prepare(LivingEntity entity, float limbAngle, float limbDistance,
            float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        FormConfig c=FormConfig.get();
        if (!c.enabled) {
            RenderTargets.body=null; RenderTargets.leftLeg=null; RenderTargets.rightLeg=null;
            return;
        }
        RenderTargets.body=body; RenderTargets.leftLeg=leftLeg; RenderTargets.rightLeg=rightLeg;
        RenderTargets.bodyX=1.0F-c.waist*0.12F+c.hips*0.025F+c.chestSize*0.035F+c.chestSpacing*0.015F;
        RenderTargets.bodyY=1.0F+c.chestHeight*0.025F+c.buttHeight*0.02F;
        RenderTargets.bodyZ=1.0F+c.chestDepth*0.055F+c.chestSize*0.035F+c.buttDepth*0.035F+c.buttSize*0.025F;
        RenderTargets.legX=1.0F+c.hips*0.12F;
        RenderTargets.legZ=1.0F+c.hips*0.055F;
    }
}
