package com.femaleform.mixin;

import com.femaleform.render.PartRegistry;
import com.femaleform.render.ShapeRenderer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin {
    @Shadow public boolean visible;
    @Shadow public float pivotX;
    @Shadow public float pivotY;
    @Shadow public float pivotZ;
    @Shadow abstract void rotate(MatrixStack matrices);

    @Inject(method="render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;IIFFFF)V",
            at=@At("HEAD"), cancellable=true)
    private void femaleform$renderProfile(MatrixStack matrices, VertexConsumer vertices,
            int light, int overlay, float red, float green, float blue, float alpha, CallbackInfo ci) {
        PartRegistry.Kind kind=PartRegistry.kindOf((ModelPart)(Object)this);
        if(kind==null) return;
        if(!visible) { ci.cancel(); return; }
        matrices.push();
        // ModelPart.render translates to its pivot before applying rotations.
        // Reproduce that vanilla transform or torso/limbs lose their model-space anchors.
        matrices.translate(pivotX / 16.0F, pivotY / 16.0F, pivotZ / 16.0F);
        rotate(matrices);
        ShapeRenderer.render(kind,matrices.peek(),vertices,light,overlay,red,green,blue,alpha);
        matrices.pop();
        ci.cancel();
    }
}
