package com.femaleform.mixin;
import com.femaleform.render.RenderTargets;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin {
    @Unique private boolean femaleform$scaled;
    @Inject(method="render", at=@At(value="INVOKE",
        target="Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V", shift=At.Shift.AFTER))
    private void femaleform$applyScale(MatrixStack matrices, VertexConsumer vertices,
            int light, int overlay, CallbackInfo ci) {
        ModelPart self=(ModelPart)(Object)this;
        float sx=1F, sz=1F;
        if (self==RenderTargets.body) { sx=RenderTargets.bodyX; sz=RenderTargets.bodyZ; }
        else if (self==RenderTargets.leftLeg || self==RenderTargets.rightLeg) {
            sx=RenderTargets.legX; sz=RenderTargets.legZ;
        }
        if (sx!=1F || sz!=1F) {
            matrices.push(); matrices.scale(sx,1F,sz); femaleform$scaled=true;
        }
    }
    @Inject(method="render", at=@At("TAIL"))
    private void femaleform$restoreScale(MatrixStack matrices, VertexConsumer vertices,
            int light, int overlay, CallbackInfo ci) {
        if (femaleform$scaled) { matrices.pop(); femaleform$scaled=false; }
    }
}
