package com.femaleform.mixin;
import com.femaleform.render.RenderTargets;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin {
    @Inject(method="render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;IIFFFF)V",
        at=@At(value="INVOKE", target="Lnet/minecraft/client/model/ModelPart;rotate(Lnet/minecraft/client/util/math/MatrixStack;)V",
        shift=At.Shift.AFTER))
    private void femaleform$applyScale(MatrixStack matrices, VertexConsumer vertices,
            int light, int overlay, float red, float green, float blue, float alpha, CallbackInfo ci) {
        ModelPart self=(ModelPart)(Object)this;
        if (self==RenderTargets.body) matrices.scale(RenderTargets.bodyX,RenderTargets.bodyY,RenderTargets.bodyZ);
        else if (self==RenderTargets.leftLeg || self==RenderTargets.rightLeg)
            matrices.scale(RenderTargets.legX,1F,RenderTargets.legZ);
    }
}
