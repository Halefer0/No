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
                              float r, float g, float b, float a, Profile p, float depth,
                              int u, int v, FormConfig c) {
        for (int i = 0; i < 24; i++) {
            float y0 = i * 0.5F, y1 = y0 + 0.5F;
            float w0 = p.halfWidth(i * 0.5F), w1 = p.halfWidth((i + 1) * 0.5F);
            band(e, out, light, overlay, r, g, b, a,
                    -w0, -w1, y0, y1, depth, u, v, i * 0.5F, (i + 1) * 0.5F, 8);
        }
        // Close the neck and waist ends; the old mesh left both ends open.
        float topWidth = p.halfWidth(0F);
        float bottomWidth = p.halfWidth(12F);
        cap(e, out, light, overlay, r, g, b, a, topWidth, 0F, depth, u, v - 4, true, 8);
        cap(e, out, light, overlay, r, g, b, a, bottomWidth, 12F, depth, u + 8, v - 4, false, 8);

        if (c.chestSize > 0.01F) {
            // Anchor the two forms symmetrically on the upper-front torso.
            // Height is a centre offset, so changing it cannot stretch the form
            // down into the waist or move only one edge of the shape.
            float spread = 0.85F + c.chestSpacing * 0.55F;
            float radius = 0.62F + c.chestSize * 0.68F;
            float centerY = 3.0F + (0.5F - c.chestHeight) * 2.0F;
            float halfHeight = 0.95F;
            float top = centerY - halfHeight, bottom = centerY + halfHeight;
            float frontZ = -depth - 0.10F - c.chestDepth;
            bump(e, out, light, overlay, r, g, b, a,
                    -spread - radius, -spread + radius, top, bottom,
                    frontZ, 20, v + 8);
            bump(e, out, light, overlay, r, g, b, a,
                    spread - radius, spread + radius, top, bottom,
                    frontZ, 24, v + 8);
        }
        if (c.buttSize > 0.01F) {
            // Two cheek volumes, each centred over its corresponding leg.
            // The previous single narrow box sat on the spine instead of the
            // left/right gluteal areas.
            float cheekCenter = 1.35F;
            float cheekRadius = 0.92F + c.buttSize * 0.72F;
            float centerY = 9.45F + (0.5F - c.buttHeight) * 2.0F;
            float halfHeight = 1.15F;
            float top = centerY - halfHeight, bottom = centerY + halfHeight;
            float backZ = depth + 0.10F + c.buttDepth;
            bump(e, out, light, overlay, r, g, b, a,
                    -cheekCenter - cheekRadius, -cheekCenter + cheekRadius,
                    top, bottom, backZ, 32, v + 8);
            bump(e, out, light, overlay, r, g, b, a,
                    cheekCenter - cheekRadius, cheekCenter + cheekRadius,
                    top, bottom, backZ, 36, v + 8);
        }
    }

    private static void leg(MatrixStack.Entry e, VertexConsumer out, int light, int overlay,
                            float r, float g, float b, float a, FormConfig c, boolean left,
                            float depth, int u, int v) {
        Profile p = Profile.of(0F, c.hips, 0.5F);
        for (int i = 0; i < 24; i++) {
            float y0 = i * 0.5F, y1 = y0 + 0.5F;
            float extra0 = p.thighExtra(y0), extra1 = p.thighExtra(y1);
            // Keep the inner edge of each leg on its vanilla position. Expand
            // only toward the outside, otherwise the two thighs drift together
            // and overlap when the hips slider is increased.
            float left0 = left ? -2F : -2F - extra0;
            float left1 = left ? -2F : -2F - extra1;
            float right0 = left ? 2F + extra0 : 2F;
            float right1 = left ? 2F + extra1 : 2F;
            legBand(e, out, light, overlay, r, g, b, a,
                    left0, left1, right0, right1, y0, y1, depth,
                    u, v, i * 0.5F, (i + 1) * 0.5F);
        }
        // Match the asymmetric top silhouette; the bottom returns to vanilla width.
        float topExtra = p.thighExtra(0F);
        legCap(e, out, light, overlay, r, g, b, a,
                left ? -2F : -2F - topExtra, left ? 2F + topExtra : 2F,
                0F, depth, u, v - 4, true);
        legCap(e, out, light, overlay, r, g, b, a,
                -2F, 2F, 12F, depth, u + 4, v - 4, false);
    }

    private static void legBand(MatrixStack.Entry e, VertexConsumer o, int l, int ov,
                                 float r, float g, float b, float a,
                                 float left0, float left1, float right0, float right1,
                                 float y0, float y1, float d, int u, int v,
                                 float texY0, float texY1) {
        quad(e,o,l,ov,r,g,b,a,new float[][]{{left0,y0,-d},{left1,y1,-d},{right1,y1,-d},{right0,y0,-d}},
                u,v+texY0,u+4,v+texY1,0,0,-1);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{right0,y0,d},{right1,y1,d},{left1,y1,d},{left0,y0,d}},
                u+8,v+texY0,u+12,v+texY1,0,0,1);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{left0,y0,d},{left1,y1,d},{left1,y1,-d},{left0,y0,-d}},
                u-4,v+texY0,u,v+texY1,-1,0,0);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{right0,y0,-d},{right1,y1,-d},{right1,y1,d},{right0,y0,d}},
                u+4,v+texY0,u+8,v+texY1,1,0,0);
    }

    private static void legCap(MatrixStack.Entry e, VertexConsumer o, int l, int ov,
                               float r, float g, float b, float a,
                               float left, float right, float y, float d,
                               int u, int v, boolean top) {
        float[][] p = top
                ? new float[][]{{left,y,-d},{left,y,d},{right,y,d},{right,y,-d}}
                : new float[][]{{left,y,-d},{right,y,-d},{right,y,d},{left,y,d}};
        quad(e,o,l,ov,r,g,b,a,p,u,v,u+4,v+4,0F,top?-1F:1F,0F);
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

    private static void bump(MatrixStack.Entry e, VertexConsumer o, int l, int ov,
                             float r, float g, float b, float a,
                             float x0, float x1, float y0, float y1, float z, int u, int v) {
        float z0 = z > 0 ? z - 0.8F : z + 0.8F;
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x0,y0,z},{x0,y1,z},{x1,y1,z},{x1,y0,z}},
                u,v,u+4,v+4,0,0,z<0?-1:1);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x1,y0,z0},{x1,y1,z0},{x0,y1,z0},{x0,y0,z0}},
                u+4,v,u+8,v+4,0,0,z<0?1:-1);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x0,y0,z0},{x0,y1,z0},{x0,y1,z},{x0,y0,z}},
                u,v,u+2,v+4,-1,0,0);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x1,y0,z},{x1,y1,z},{x1,y1,z0},{x1,y0,z0}},
                u+2,v,u+4,v+4,1,0,0);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x0,y1,z},{x0,y1,z0},{x1,y1,z0},{x1,y1,z}},
                u,v,u+4,v+2,0,1,0);
        quad(e,o,l,ov,r,g,b,a,new float[][]{{x0,y0,z0},{x0,y0,z},{x1,y0,z},{x1,y0,z0}},
                u,v+2,u+4,v+4,0,-1,0);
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
