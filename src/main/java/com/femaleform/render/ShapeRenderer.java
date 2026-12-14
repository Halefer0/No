package com.femaleform.render;

import com.femaleform.config.FormConfig;
import com.femaleform.geometry.Profile;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix3f;
import net.minecraft.util.math.Matrix4f;

/** Custom pixel-space body geometry using the vanilla 64x64 player-skin atlas. */
public final class ShapeRenderer {
    private ShapeRenderer() {}

    public static void render(PartRegistry.Kind kind, MatrixStack.Entry entry, VertexConsumer out,
                              int light, int overlay, float red, float green, float blue, float alpha) {
        FormConfig c = FormConfig.get();
        boolean outer = kind == PartRegistry.Kind.JACKET
                || kind == PartRegistry.Kind.RIGHT_PANTS || kind == PartRegistry.Kind.LEFT_PANTS;

        if (kind == PartRegistry.Kind.BODY || kind == PartRegistry.Kind.JACKET) {
            // Torso box UV origins: body (16,16), jacket (16,32).
            // The front face starts four pixels to the right of the box origin.
            float depth = outer ? 2.25F : 2.0F;
            torso(entry, out, light, overlay, red, green, blue, alpha,
                    Profile.of(c.waist, c.hips, c.waistHeight), depth,
                    20, outer ? 36 : 20, c);
        } else {
            boolean left = kind == PartRegistry.Kind.LEFT_LEG || kind == PartRegistry.Kind.LEFT_PANTS;
            // Right pants use (0,32); left pants use (0,48). The left base leg
            // instead uses (16,48), so its front-face U coordinate is different.
            int u = outer ? 4 : (left ? 20 : 4);
            int v = outer ? (left ? 52 : 36) : (left ? 52 : 20);
            leg(entry, out, light, overlay, red, green, blue, alpha, c, left,
                    outer ? 2.25F : 2.0F, u, v);
        }
    }

    private static void torso(MatrixStack.Entry e, VertexConsumer out, int light, int overlay,
                              float r, float g, float b, float a, Profile profile, float depth,
                              int u, int v, FormConfig c) {
        // A continuous torso surface: chest and gluteal volume are displacement
        // fields on the torso itself, never separate cuboids or layered plates.
        final int nx = 16, ny = 24;
        for (int j = 0; j < ny; j++) {
            float y0 = 12F * j / ny, y1 = 12F * (j + 1) / ny;
            float w0 = profile.halfWidth(y0), w1 = profile.halfWidth(y1);
            for (int i = 0; i < nx; i++) {
                float x00 = -w0 + 2F*w0*i/nx, x01 = -w0 + 2F*w0*(i+1)/nx;
                float x10 = -w1 + 2F*w1*i/nx, x11 = -w1 + 2F*w1*(i+1)/nx;
                float[] p00 = torsoPoint(x00,y0,depth,c,true);
                float[] p01 = torsoPoint(x01,y0,depth,c,true);
                float[] p11 = torsoPoint(x11,y1,depth,c,true);
                float[] p10 = torsoPoint(x10,y1,depth,c,true);
                float u00=u+4F+(float)i/nx*8F, u01=u+4F+(float)(i+1)/nx*8F;
                surfaceQuad(e,out,light,overlay,r,g,b,a,new float[][]{p00,p10,p11,p01},
                    profile,depth,c,true,u00,v+y0,u01,v+y1);

                float[] b00=torsoPoint(x00,y0,depth,c,false);
                float[] b01=torsoPoint(x01,y0,depth,c,false);
                float[] b11=torsoPoint(x11,y1,depth,c,false);
                float[] b10=torsoPoint(x10,y1,depth,c,false);
                surfaceQuad(e,out,light,overlay,r,g,b,a,new float[][]{b01,b11,b10,b00},
                    profile,depth,c,false,u+12F+(float)i/nx*8F,v+y0,
                    u+12F+(float)(i+1)/nx*8F,v+y1);
            }
        }
        // Close the left and right sides with the correct 4-pixel skin strips.
        for (int j=0;j<ny;j++) {
            float y0=12F*j/ny,y1=12F*(j+1)/ny;
            float w0=profile.halfWidth(y0),w1=profile.halfWidth(y1);
            for(int k=0;k<8;k++) {
                float t0=k/8F,t1=(k+1)/8F;
                for(int side : new int[]{-1,1}) {
                    float x0=side*(side<0?w0:w0),x1=side*w1;
                    float zf0=torsoPoint(x0,y0,depth,c,true)[2], zb0=torsoPoint(x0,y0,depth,c,false)[2];
                    float zf1=torsoPoint(x1,y1,depth,c,true)[2], zb1=torsoPoint(x1,y1,depth,c,false)[2];
                    float za0=zf0+(zb0-zf0)*t0, za1=zf0+(zb0-zf0)*t1;
                    float zbA=zf1+(zb1-zf1)*t0, zbB=zf1+(zb1-zf1)*t1;
                    float uu=side<0?u-4F:u+8F;
                    quad(e,out,light,overlay,r,g,b,a,new float[][]{
                        {x0,y0,za0},{x1,y1,zbA},{x1,y1,zbB},{x0,y0,za1}},
                        uu+4F*t0,v+y0,uu+4F*t1,v+y1,side,0,0);
                }
            }
        }
        cap(e,out,light,overlay,r,g,b,a,profile.halfWidth(0),0,depth,u,v-4,true,8);
        cap(e,out,light,overlay,r,g,b,a,profile.halfWidth(12),12,depth,u+8,v-4,false,8);
    }

    private static float[] torsoPoint(float x,float y,float depth,FormConfig c,boolean front) {
        float z=front?-depth:depth;
        float chest=0F,butt=0F;
        if(c.chestButtEnabled) {
            float cy=2.8F+(c.chestHeight-0.5F)*3F;
            float cx=0.95F+0.9F*c.chestSpacing;
            float amp=(0.25F+1.6F*c.chestSize)*(0.4F+0.6F*c.chestDepth);
            if(front) {
                chest=gaussian(x-cx,y-cy,1.05F,1.55F)*amp
                     +gaussian(x+cx,y-cy,1.05F,1.55F)*amp;
            } else {
                float by=9.0F+(c.buttHeight-0.5F)*2.5F;
                float ba=(0.25F+1.5F*c.buttSize)*(0.4F+0.6F*c.buttDepth);
                butt=(gaussian(x-1.35F,y-by,1.45F,1.75F)
                     +gaussian(x+1.35F,y-by,1.45F,1.75F))*ba;
            }
        }
        float dynamic=front?com.femaleform.physics.BodyDynamics.chest():
                                  com.femaleform.physics.BodyDynamics.buttocks();
        z += front?-(chest+dynamic*gaussian(x,y-2.8F,2.2F,2.4F)):
                    (butt+dynamic*gaussian(x,y-9F,2.6F,2.5F));
        return new float[]{x,y,z};
    }

    private static void surfaceQuad(MatrixStack.Entry e,VertexConsumer o,int light,int overlay,
                                     float r,float g,float b,float a,float[][] p,
                                     Profile profile,float depth,FormConfig c,boolean front,
                                     float u0,float v0,float u1,float v1) {
        float[][] uv={{u0,v0},{u0,v1},{u1,v1},{u1,v0}};
        Matrix4f model=e.getModel();
        Matrix3f normal=e.getNormal();
        for(int i=0;i<4;i++) {
            float x=p[i][0],y=p[i][1],step=0.06F;
            float dx=(torsoPoint(x+step,y,depth,c,front)[2]-torsoPoint(x-step,y,depth,c,front)[2])/(2F*step);
            float dy=(torsoPoint(x,y+step,depth,c,front)[2]-torsoPoint(x,y-step,depth,c,front)[2])/(2F*step);
            float nx=front?dx:-dx,ny=front?dy:-dy,nz=front?-1F:1F;
            float len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
            nx/=len;ny/=len;nz/=len;
            o.vertex(model,x/16F,y/16F,p[i][2]/16F).color(r,g,b,a)
             .texture(uv[i][0]/64F,uv[i][1]/64F).overlay(overlay).light(light)
             .normal(normal,nx,ny,nz).next();
        }
    }

    private static float gaussian(float x,float y,float sx,float sy) {
        return (float)Math.exp(-0.5F*((x*x)/(sx*sx)+(y*y)/(sy*sy)));
    }

    private static void leg(MatrixStack.Entry e, VertexConsumer out, int light, int overlay,
                            float r, float g, float b, float a, FormConfig c, boolean left,
                            float depth, int u, int v) {
        // Rounded, continuous thigh cross-section. UVs travel around the vanilla
        // 16-pixel leg perimeter, so the skin remains aligned instead of becoming
        // square horizontal texture bands.
        final int around=16, steps=24;
        Profile profile=Profile.of(0F,c.hips,0.5F);
        for(int j=0;j<steps;j++) {
            float y0=12F*j/steps,y1=12F*(j+1)/steps;
            float extra0=profile.thighExtra(y0),extra1=profile.thighExtra(y1);
            float bounce=com.femaleform.physics.BodyDynamics.thigh();
            for(int i=0;i<around;i++) {
                float a0=(float)(2*Math.PI*i/around),a1=(float)(2*Math.PI*(i+1)/around);
                float[] p0=legPoint(a0,y0,depth,extra0,bounce,left);
                float[] p1=legPoint(a1,y0,depth,extra0,bounce,left);
                float[] p2=legPoint(a1,y1,depth,extra1,bounce,left);
                float[] p3=legPoint(a0,y1,depth,extra1,bounce,left);
                float tex0=legPerimeter(a0),tex1=legPerimeter(a1);
                if(tex1<tex0) tex1=16F;
                float baseU=u-4F;
                quad(e,out,light,overlay,r,g,b,a,new float[][]{p0,p1,p2,p3},
                    baseU+tex0,v+y0,baseU+tex1,v+y1,
                    (float)Math.sin((a0+a1)*0.5F),0F,(float)Math.cos((a0+a1)*0.5F));
            }
        }
    }

    private static float[] legPoint(float angle,float y,float depth,float extra,float bounce,boolean left) {
        float width=2F+extra;
        float x=(float)Math.sin(angle)*width;
        if(left) x=-x;
        float z=(float)Math.cos(angle)*depth;
        float thighWeight=1F-smooth01(y/7F);
        z += bounce*thighWeight*(float)Math.cos(angle);
        return new float[]{x,y,z};
    }

    private static float legPerimeter(float angle) {
        // Front (-Z) occupies atlas U=4..8; side/back strips follow vanilla's
        // 0..16 perimeter order.
        float a=(float)Math.atan2(Math.sin(angle),-Math.cos(angle));
        if(a<0)a+=(float)(2*Math.PI);
        return 4F+a*(16F/(float)(2*Math.PI));
    }

    private static float smooth01(float x) {
        x=Math.max(0F,Math.min(1F,x));
        return x*x*(3F-2F*x);
    }

    private static void cap(MatrixStack.Entry e, VertexConsumer o, int l, int ov,
                            float r, float g, float b, float a, float w, float y, float d,
                            int u, int v, boolean top, int uvWidth) {
        float[][] p = top
                ? new float[][]{{-w,y,-d},{-w,y,d},{w,y,d},{w,y,-d}}
                : new float[][]{{-w,y,-d},{w,y,-d},{w,y,d},{-w,y,d}};
        float nx = 0F, ny = top ? -1F : 1F, nz = 0F;
        quad(e, o, l, ov, r, g, b, a, p, u, v, u + uvWidth, v + 4, nx, ny, nz);
    }

    private static void band(MatrixStack.Entry e, VertexConsumer o, int l, int ov,
                             float r, float g, float b, float a,
                             float left0, float left1, float y0, float y1, float d,
                             int u, int v, float texY0, float texY1, int faceWidth) {
        float right0 = -left0, right1 = -left1;
        quad(e,o,l,ov,r,g,b,a,new float[][]{{left0,y0,-d},{left1,y1,-d},{right1,y1,-d},{right0,y0,-d}},
                u,v+texY0,u+8,v+texY1,0,0,-1);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{right0,y0,d},{right1,y1,d},{left1,y1,d},{left0,y0,d}},
                u+faceWidth+4,v+texY0,u+faceWidth+4+faceWidth,v+texY1,0,0,1);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{left0,y0,d},{left1,y1,d},{left1,y1,-d},{left0,y0,-d}},
                u-4,v+texY0,u,v+texY1,-1,0,0);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{right0,y0,-d},{right1,y1,-d},{right1,y1,d},{right0,y0,d}},
                u+faceWidth,v+texY0,u+faceWidth+4,v+texY1,1,0,0);
    }

    private static float clamp01(float value) {
        return Float.isNaN(value) || Float.isInfinite(value) ? 0F : Math.max(0F,Math.min(1F,value));
    }

    private static void quad(MatrixStack.Entry e, VertexConsumer o, int light, int overlay,
                             float r, float g, float b, float a, float[][] p,
                             float u0, float v0, float u1, float v1,
                             float nx, float ny, float nz) {
        float[][] uv = {{u0,v0},{u0,v1},{u1,v1},{u1,v0}};
        Matrix4f model = e.getModel();
        Matrix3f normal = e.getNormal();
        for (int i = 0; i < 4; i++) {
            o.vertex(model, p[i][0]/16F, p[i][1]/16F, p[i][2]/16F)
             .color(r,g,b,a).texture(uv[i][0]/64F,uv[i][1]/64F)
             .overlay(overlay).light(light).normal(normal,nx,ny,nz).next();
        }
    }
}
