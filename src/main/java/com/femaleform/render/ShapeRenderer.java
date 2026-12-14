package com.femaleform.render;

import com.femaleform.config.FormConfig;
import com.femaleform.geometry.Profile;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix3f;
import net.minecraft.util.math.Matrix4f;

/**
 * Pixel-aligned replacement geometry. It is emitted in the part's own local
 * coordinate system after ModelPart.rotate(), so animation and player pose remain intact.
 */
public final class ShapeRenderer {
    private ShapeRenderer() {}

    public static void render(PartRegistry.Kind kind, MatrixStack.Entry entry, VertexConsumer out,
                              int light, int overlay, float red, float green, float blue, float alpha) {
        FormConfig c=FormConfig.get();
        boolean outer=kind==PartRegistry.Kind.JACKET || kind==PartRegistry.Kind.RIGHT_PANTS || kind==PartRegistry.Kind.LEFT_PANTS;
        float inflate=outer?0.25F:0F;
        if (kind==PartRegistry.Kind.BODY || kind==PartRegistry.Kind.JACKET) {
            Profile p=Profile.of(c.waist,c.hips,c.waistHeight);
            torso(entry,out,light,overlay,red,green,blue,alpha,p,2.5F+inflate,
                  outer?20:20,outer?36:20, c);
        } else {
            boolean left=kind==PartRegistry.Kind.LEFT_LEG || kind==PartRegistry.Kind.LEFT_PANTS;
            leg(entry,out,light,overlay,red,green,blue,alpha,c,left,2.0F+inflate,
                left?(outer?20:20):(outer?4:4),left?(outer?52:52):(outer?36:20));
        }
    }

    private static void torso(MatrixStack.Entry e, VertexConsumer out, int light, int overlay,
                              float r,float g,float b,float a, Profile p,float depth,
                              int u0,int v0, FormConfig c) {
        for(int i=0;i<24;i++) {
            float y0=-12F+i*0.5F, y1=y0+0.5F;
            float w0=p.halfWidth(i*0.5F), w1=p.halfWidth((i+1)*0.5F);
            band(e,out,light,overlay,r,g,b,a,-w0,-w1,y0,y1,depth,u0,v0);
        }
        // Chest and rear volumes are separate, stepped pixel forms rather than a global scale.
        if(c.chestSize>0.01F) {
            float spread=0.55F+c.chestSpacing*0.75F;
            float radius=0.45F+c.chestSize*0.95F;
            float top=-10.2F+c.chestHeight*1.8F, bottom=top+1.9F;
            bump(e,out,light,overlay,r,g,b,a,-spread-radius,-spread+radius,top,bottom,
                 -depth-0.12F-c.chestDepth*1.0F, 20, v0+8);
            bump(e,out,light,overlay,r,g,b,a,spread-radius,spread+radius,top,bottom,
                 -depth-0.12F-c.chestDepth*1.0F, 24, v0+8);
        }
        if(c.buttSize>0.01F) {
            float w=1.0F+c.buttSize*1.1F;
            float top=-3.7F+c.buttHeight*1.2F, bottom=top+2.0F;
            bump(e,out,light,overlay,r,g,b,a,-w,w,top,bottom,
                 depth+0.12F+c.buttDepth*1.0F,32,v0+8);
        }
    }

    private static void leg(MatrixStack.Entry e, VertexConsumer out, int light, int overlay,
                            float r,float g,float b,float a, FormConfig c, boolean left,
                            float depth,int u,int v) {
        Profile p=Profile.of(0F,c.hips,0.5F);
        for(int i=0;i<24;i++) {
            float y0=i*0.5F, y1=y0+0.5F;
            float w0=2F+p.thighExtra(y0), w1=2F+p.thighExtra(y1);
            if(left) { w0=Math.min(3.0F,w0); w1=Math.min(3.0F,w1); }
            band(e,out,light,overlay,r,g,b,a,-w0,-w1,y0,y1,depth,u,v);
        }
    }

    private static void band(MatrixStack.Entry e,VertexConsumer o,int l,int ov,float r,float g,float b,float a,
                             float left0,float left1,float y0,float y1,float d,int u,int v) {
        float right0=-left0,right1=-left1;
        // Front, back, left and right faces. UVs stay within the corresponding skin atlas panels.
        quad(e,o,l,ov,r,g,b,a, new float[][]{{left0,y0,-d},{left1,y1,-d},{right1,y1,-d},{right0,y0,-d}}, u,v+iV(y0),u+8,v+iV(y1),0,0,-1);
        quad(e,o,l,ov,r,g,b,a, new float[][]{{right0,y0,d},{right1,y1,d},{left1,y1,d},{left0,y0,d}}, u+12,v+iV(y0),u+20,v+iV(y1),0,0,1);
        quad(e,o,l,ov,r,g,b,a, new float[][]{{left0,y0,d},{left1,y1,d},{left1,y1,-d},{left0,y0,-d}}, u-4,v+iV(y0),u,v+iV(y1),-1,0,0);
        quad(e,o,l,ov,r,g,b,a, new float[][]{{right0,y0,-d},{right1,y1,-d},{right1,y1,d},{right0,y0,d}}, u+8,v+iV(y0),u+12,v+iV(y1),1,0,0);
    }
    private static int iV(float y) { return Math.max(0,Math.min(12,Math.round(y+12F))); }

    private static void bump(MatrixStack.Entry e,VertexConsumer o,int l,int ov,float r,float g,float b,float a,
                             float x0,float x1,float y0,float y1,float z,int u,int v) {
        float z0=z>0?z-0.8F:z+0.8F;
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x0,y0,z},{x0,y1,z},{x1,y1,z},{x1,y0,z}},u,v,u+4,v+4,0,0,z<0?-1:1);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x1,y0,z0},{x1,y1,z0},{x0,y1,z0},{x0,y0,z0}},u+4,v,u+8,v+4,0,0,z<0?1:-1);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x0,y0,z0},{x0,y1,z0},{x0,y1,z},{x0,y0,z}},u,v,u+2,v+4,-1,0,0);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x1,y0,z},{x1,y1,z},{x1,y1,z0},{x1,y0,z0}},u+2,v,u+4,v+4,1,0,0);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x0,y1,z},{x0,y1,z0},{x1,y1,z0},{x1,y1,z}},u,v,u+4,v+2,0,1,0);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x0,y0,z0},{x0,y0,z},{x1,y0,z},{x1,y0,z0}},u,v+2,u+4,v+4,0,-1,0);
    }

    private static void quad(MatrixStack.Entry e,VertexConsumer o,int light,int overlay,
                             float r,float g,float b,float a,float[][] p,
                             float u0,float v0,float u1,float v1,float nx,float ny,float nz) {
        float[][] uv={{u0,v1},{u0,v0},{u1,v0},{u1,v1}};
        Matrix4f model=e.getModel(); Matrix3f normal=e.getNormal();
        for(int i=0;i<4;i++) {
            o.vertex(model,p[i][0]/16F,p[i][1]/16F,p[i][2]/16F)
             .color(r,g,b,a).texture(uv[i][0]/64F,uv[i][1]/64F)
             .overlay(overlay).light(light).normal(normal,nx,ny,nz).next();
        }
    }
}
