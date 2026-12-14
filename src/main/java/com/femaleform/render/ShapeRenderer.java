package com.femaleform.render;

import com.femaleform.config.FormConfig;
import com.femaleform.geometry.Profile;
import com.femaleform.physics.BodyPhysics;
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

        // Match the original mod's profiled, layered bump layout. Its UVs are
        // projected from the torso skin surface instead of sampling tiny fixed
        // 4x4 patches (which caused the visible texture smearing in the port).
        if (c.chestButtEnabled && c.chestSize > 0.01F) {
            profiledBump(e, out, light, overlay, r, g, b, a, p, true,
                    c.chestSize, c.chestSpacing, c.chestHeight, c.chestDepth,
                    depth, u - 4, v - 4, BodyPhysics.chestOffset());
        }
        if (c.chestButtEnabled && c.buttSize > 0.01F) {
            profiledBump(e, out, light, overlay, r, g, b, a, p, false,
                    c.buttSize, 0F, c.buttHeight, c.buttDepth,
                    depth, u - 4, v - 4, BodyPhysics.buttOffset());
        }
    }

    private static void leg(MatrixStack.Entry e, VertexConsumer out, int light, int overlay,
                            float r, float g, float b, float a, FormConfig c, boolean left,
                            float depth, int u, int v) {
        Profile p = Profile.of(0F, c.hips, 0.5F);
        for (int i = 0; i < 24; i++) {
            float y0 = i * 0.5F, y1 = y0 + 0.5F;
            float extra0 = p.thighExtra(y0) + BodyPhysics.thighOffset() * (1F - y0 / 12F), extra1 = p.thighExtra(y1) + BodyPhysics.thighOffset() * (1F - y1 / 12F);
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
        float topExtra = p.thighExtra(0F) + BodyPhysics.thighOffset();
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
        // Eight longitudinal facets approximate an oval thigh cross-section.
        // The front and rear halves keep sampling their respective skin regions.
        float center0 = (left0 + right0) * 0.5F;
        float center1 = (left1 + right1) * 0.5F;
        float radiusX0 = (right0 - left0) * 0.5F;
        float radiusX1 = (right1 - left1) * 0.5F;
        for (int face = 0; face < 8; face++) {
            float a0 = -((float)Math.PI) + face * ((float)Math.PI / 4F);
            float a1 = a0 + (float)Math.PI / 4F;
            float mid = (a0 + a1) * 0.5F;
            float x00 = center0 + radiusX0 * (float)Math.cos(a0);
            float x01 = center1 + radiusX1 * (float)Math.cos(a0);
            float x10 = center1 + radiusX1 * (float)Math.cos(a1);
            float x11 = center0 + radiusX0 * (float)Math.cos(a1);
            float z0a = d * (float)Math.sin(a0), z1a = d * (float)Math.sin(a1);
            boolean front = Math.sin(mid) < 0F;
            float texU0 = front ? u : u + 8F;
            float texU1 = front ? u + 4F : u + 12F;
            float nx = (float)Math.cos(mid);
            float nz = (float)Math.sin(mid);
            float[][] points = {
                {x00,y0,z0a},{x01,y1,z0a},{x10,y1,z1a},{x11,y0,z1a}
            };
            quad(e,o,l,ov,r,g,b,a,points,texU0,v+texY0,texU1,v+texY1,nx,0F,nz);
        }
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

    private static void profiledBump(MatrixStack.Entry e, VertexConsumer o, int l, int ov,
                                     float r, float g, float b, float a, Profile profile,
                                     boolean front, float size, float spacing, float height,
                                     float depthSetting, float torsoDepth, int u0, int v0, float motion) {
        size = clampMassify(size);
        float span = front ? 3.0F + 2.0F * size : 2.8F + 1.8F * size;
        float inner = front ? 0.1F + 0.8F * clamp01(spacing) : 0.12F;
        float top = (front ? 1.25F : 7.6F) + 2F * (clamp01(height) - 0.5F);
        float h = front ? 2.5F + 2.6F * size : 3F + 2.2F * size;
        if (!front && top + h > 12F) top = 12F - h;
        float bottom = top + h;
        float limit = profile == null ? 4F : profile.halfWidth((top + bottom) * 0.5F);
        inner = Math.min(inner, limit * 0.35F);
        float outer = inner + span;
        float bumpDepth = 0.5F * (0.5F + 2.0F * size + clamp01(depthSetting));
        int layers = Math.max(2, Math.min(16, Math.round(bumpDepth / 0.25F)));
        float insetX = (front ? 0.22F : 0.18F) * (outer - inner);
        float insetTop = (front ? 0.30F : 0.25F) * h;
        float insetBottom = (front ? 0.12F : 0.12F) * h;
        float zSign = front ? -1F : 1F;
        float baseZ = zSign * torsoDepth;

        for (int side : new int[]{-1, 1}) {
            for (int i = 0; i < layers; i++) {
                float t0 = layers == 1 ? 0F : (float)i / layers;
                float t1 = (float)(i + 1) / layers;
                float in0 = inner + insetX * t0, out0 = outer - insetX * t0;
                float in1 = inner + insetX * t1, out1 = outer - insetX * t1;
                float wave0 = motion * (0.55F + 0.45F * (float)Math.sin(t0 * Math.PI));
                float wave1 = motion * (0.55F + 0.45F * (float)Math.sin(t1 * Math.PI));
                float top0 = top + insetTop * t0 + wave0 * 0.16F, top1 = top + insetTop * t1 + wave1 * 0.16F;
                float bot0 = bottom - insetBottom * t0 + wave0 * 0.16F, bot1 = bottom - insetBottom * t1 + wave1 * 0.16F;
                float z0 = baseZ + zSign * bumpDepth * (float)Math.sin(t0 * Math.PI * 0.5F) + wave0;
                float z1 = baseZ + zSign * bumpDepth * (float)Math.sin(t1 * Math.PI * 0.5F) + wave1;

                float xIn0 = side * in0, xOut0 = side * out0;
                float xIn1 = side * in1, xOut1 = side * out1;
                float[][] frontFace = {
                    {xIn1, top1, z1}, {xOut1, top1, z1},
                    {xOut1, bot1, z1}, {xIn1, bot1, z1}
                };
                projectedQuad(e,o,l,ov,r,g,b,a,frontFace,profile,front,u0,v0,0F,0F,zSign);

                // Stepped top and bottom bevels between consecutive layers.
                float[][] topFace = {
                    {xIn0,top0,z0},{xOut0,top0,z0},
                    {xOut1,top1,z1},{xIn1,top1,z1}
                };
                projectedQuad(e,o,l,ov,r,g,b,a,topFace,profile,front,u0,v0,0F,-1F,0F);
                float[][] bottomFace = {
                    {xIn0,bot0,z0},{xIn1,bot1,z1},
                    {xOut1,bot1,z1},{xOut0,bot0,z0}
                };
                projectedQuad(e,o,l,ov,r,g,b,a,bottomFace,profile,front,u0,v0,0F,1F,0F);

                float[][] innerFace = {
                    {xIn0,top0,z0},{xIn1,top1,z1},
                    {xIn1,bot1,z1},{xIn0,bot0,z0}
                };
                projectedQuad(e,o,l,ov,r,g,b,a,innerFace,profile,front,u0,v0,-(float)side,0F,0F);
                float[][] outerFace = {
                    {xOut0,top0,z0},{xOut0,bot0,z0},
                    {xOut1,bot1,z1},{xOut1,top1,z1}
                };
                projectedQuad(e,o,l,ov,r,g,b,a,outerFace,profile,front,u0,v0,(float)side,0F,0F);
            }
        }
    }

    private static void projectedQuad(MatrixStack.Entry e, VertexConsumer o, int light, int overlay,
                                      float r, float g, float b, float a, float[][] p,
                                      Profile profile, boolean front, int u0, int v0,
                                      float nx, float ny, float nz) {
        Matrix4f model = e.getModel();
        Matrix3f normal = e.getNormal();
        for (int i = 0; i < 4; i++) {
            float y = Math.max(0.3F, Math.min(11.7F, p[i][1]));
            float half = profile == null ? 4F : profile.halfWidth(y);
            half = Math.max(0.5F, half);
            float across = (p[i][0] + half) / (2F * half) * 8F;
            across = Math.max(0.3F, Math.min(7.7F, across));
            float texU = front ? u0 + 4F + across : u0 + 24F - across;
            float texV = v0 + 4F + y;
            o.vertex(model,p[i][0]/16F,p[i][1]/16F,p[i][2]/16F)
             .color(r,g,b,a).texture(texU/64F,texV/64F)
             .overlay(overlay).light(light).normal(normal,nx,ny,nz).next();
        }
    }

    private static float clampMassify(float value) {
        return Float.isNaN(value) || Float.isInfinite(value) ? 0F : Math.max(0F, Math.min(2.5F, value));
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
