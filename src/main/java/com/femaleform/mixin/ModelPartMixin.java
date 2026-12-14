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
        // In 1.17.1 ModelPart.rotate() already applies the pivot translation
        // and the part rotation. Translating here as well doubled the leg Y pivot
        // (12 px), which made both legs render too low and detached from the hips.
        rotate(matrices);
        ShapeRenderer.render(kind,matrices.peek(),vertices,light,overlay,red,green,blue,alpha);
        matrices.pop();
        ci.cancel();
    }
}
