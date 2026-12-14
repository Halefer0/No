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

        // Match the original mod's profiled, layered bump layout. Its UVs are
        // projected from the torso skin surface instead of sampling tiny fixed
        // 4x4 patches (which caused the visible texture smearing in the port).
        if (c.chestButtEnabled && c.chestSize > 0.01F) {
            profiledBump(e, out, light, overlay, r, g, b, a, p, true,
                    c.chestSize, c.chestSpacing, c.chestHeight, c.chestDepth,
                    depth, u - 4, v - 4);
        }
        if (c.chestButtEnabled && c.buttSize > 0.01F) {
            profiledBump(e, out, light, overlay, r, g, b, a, p, false,
                    c.buttSize, 0F, c.buttHeight, c.buttDepth,
                    depth, u - 4, v - 4);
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

    /**
     * Recreates the original Female Form layered bump geometry. The source mod
     * projects each bump vertex back onto the torso's front/back skin UV region.
     */
    /**
     * Rounded half-ellipsoid bumps. The old port used stacked rectangular
     * layers, which produced visibly flattened side walls.
     */
    private static void profiledBump(MatrixStack.Entry e, VertexConsumer o, int l, int ov,
                                     float r, float g, float b, float a, Profile profile,
                                     boolean front, float size, float spacing, float height,
                                     float depthSetting, float torsoDepth, int u0, int v0) {
        size = clamp01(size);
        float requestedSpan = front ? 3.0F + size : 2.12F + 0.8F * size;
        float inner = front ? 0.1F + 0.8F * clamp01(spacing) : 0.12F;
        float top = (front ? 1.25F : 7.6F) + 2F * (clamp01(height) - 0.5F);
        float h = front ? 2.5F + 2F * size : 3F + 1.6F * size;
        if (!front && top + h > 12F) top = 12F - h;
        float bottom = top + h;
        float centerY = (top + bottom) * 0.5F;
        float halfWidth = profile == null ? 4F : profile.halfWidth(centerY);
        float span = Math.min(requestedSpan, Math.max(0.65F, halfWidth - inner));
        float radiusX = span * 0.5F;
        float radiusY = h * 0.5F;
        float bumpDepth = 0.5F * (0.5F + 2.5F * size + clamp01(depthSetting));
        float zSign = front ? -1F : 1F;
        float baseZ = zSign * torsoDepth;
        final int rings = 8;
        final int segments = 20;

        for (int side : new int[]{-1, 1}) {
            float centerX = side * (inner + radiusX);
            for (int ring = 0; ring < rings; ring++) {
                float radial0 = (float) ring / rings;
                float radial1 = (float) (ring + 1) / rings;
                for (int seg = 0; seg < segments; seg++) {
                    double a0 = (Math.PI * 2.0 * seg) / segments;
                    double a1 = (Math.PI * 2.0 * (seg + 1)) / segments;
                    float[][] points = new float[4][3];
                    setDomePoint(points[0], centerX, centerY, radiusX, radiusY, baseZ, zSign, bumpDepth, radial0, a0);
                    setDomePoint(points[1], centerX, centerY, radiusX, radiusY, baseZ, zSign, bumpDepth, radial1, a0);
                    setDomePoint(points[2], centerX, centerY, radiusX, radiusY, baseZ, zSign, bumpDepth, radial1, a1);
                    setDomePoint(points[3], centerX, centerY, radiusX, radiusY, baseZ, zSign, bumpDepth, radial0, a1);

                    float midAngle = (float) ((a0 + a1) * 0.5);
                    float midRadial = (radial0 + radial1) * 0.5F;
                    float nx = (float)Math.cos(midAngle) * midRadial / Math.max(0.01F, radiusX);
                    float ny = (float)Math.sin(midAngle) * midRadial / Math.max(0.01F, radiusY);
                    float nz = (float)Math.sqrt(Math.max(0.001F, 1F - midRadial * midRadial)) / Math.max(0.01F, bumpDepth);
                    float normalLength = (float)Math.sqrt(nx*nx + ny*ny + nz*nz);
                    nx /= normalLength; ny /= normalLength; nz = zSign * nz / normalLength;
                    projectedQuad(e,o,l,ov,r,g,b,a,points,profile,front,u0,v0,nx,ny,nz);
                }
            }
        }
    }

    private static void setDomePoint(float[] out, float cx, float cy, float rx, float ry,
                                     float baseZ, float zSign, float depth,
                                     float radial, double angle) {
        float cos = (float)Math.cos(angle);
        float sin = (float)Math.sin(angle);
        out[0] = cx + rx * radial * cos;
        out[1] = cy + ry * radial * sin;
        out[2] = baseZ + zSign * depth * (float)Math.sqrt(Math.max(0F, 1F-radial*radial));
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
