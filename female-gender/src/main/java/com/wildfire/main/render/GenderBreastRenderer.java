package com.wildfire.main.render;

import com.wildfire.main.config.PlayerGenderConfig;
import com.wildfire.main.physics.BreastPhysicsSimulator;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.math.Vec3f;

/**
 * 1.17.1 adaptation of the 5.0 breast mesh: five skin-mapped faces per side,
 * default UVs from the 5.0 UVs class, and torso-relative transforms.
 */
public final class GenderBreastRenderer {
    private GenderBreastRenderer() {}

    public static void render(AbstractClientPlayerEntity player,
                              PlayerEntityModel<AbstractClientPlayerEntity> model,
                              MatrixStack matrices, VertexConsumerProvider consumers, int light, float tickDelta) {
        if (player.isInvisible()) return;
        PlayerGenderConfig config = PlayerGenderConfig.load(player.getUuid());
        if (config.gender != 0 || config.bustSize < 0.02f) return;
        if (!config.showInArmor && !player.getEquippedStack(EquipmentSlot.CHEST).isEmpty()) return;

        VertexConsumer base = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(player.getSkinTexture()));
        float bust = config.bustSize;
        float breastSize = Math.min(bust * 1.5f, 0.7f);
        if (bust > 0.7f) breastSize = bust;
        if (breastSize < 0.02f) return;
        float zOffset = 0.0625f - bust * 0.0625f;
        breastSize += Math.abs(bust - 0.7f);
        float rotation = Math.min(Math.min(breastSize, breastSize + 0.2f), 1.0f);
        float outward = Math.min(Math.round(config.cleavage * 100.0f), 10.0f);
        float scale = Math.max(0.25f, 0.55f + bust * 0.75f);

        matrices.push();
        model.body.rotate(matrices);
        renderSide(player, base, matrices, light, tickDelta, true, false, config, zOffset, rotation, outward, scale);
        renderSide(player, base, matrices, light, tickDelta, false, false, config, zOffset, rotation, outward, scale);
        if (model.jacket.visible) {
            matrices.push();
            matrices.translate(0, 0, -0.015f);
            matrices.scale(1.05f, 1.05f, 1.05f);
            renderSide(player, base, matrices, light, tickDelta, true, true, config, zOffset, rotation, outward, scale);
            renderSide(player, base, matrices, light, tickDelta, false, true, config, zOffset, rotation, outward, scale);
            matrices.pop();
        }
        matrices.pop();
    }

    private static void renderSide(AbstractClientPlayerEntity player, VertexConsumer consumer, MatrixStack matrices, int light, float tickDelta,
                                   boolean left, boolean overlay, PlayerGenderConfig config, float zOffset,
                                   float rotation, float outward, float scale) {
        matrices.push();
        float sign = left ? -1.0f : 1.0f;
        BreastPhysicsSimulator.Pose physics = BreastPhysicsSimulator.get(player.getUuid(), left, tickDelta);
        matrices.translate(physics.x / 16.0f, physics.y / 16.0f, 0);
        matrices.multiply(Vec3f.POSITIVE_X.getDegreesQuaternion(physics.rotation));
        matrices.translate(sign * config.offsetX * 0.0625, 0.05625 - config.offsetY * 0.0625,
            zOffset - 0.125 - config.offsetZ * 0.0425);
        if (!config.uniboob) matrices.translate(sign * 0.125, 0, 0);
        matrices.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(left ? outward : -outward));
        if (!config.uniboob) matrices.translate(-sign * 0.125, 0, 0);
        matrices.multiply(Vec3f.POSITIVE_X.getDegreesQuaternion(-35.0f * rotation));
        matrices.scale(scale, scale, scale);
        drawFiveFaceBox(consumer, matrices, light, left, overlay);
        matrices.pop();
    }

    private static void drawFiveFaceBox(VertexConsumer consumer, MatrixStack matrices,
                                        int light, boolean left, boolean overlay) {
        float x = left ? -4.0f : 0.0f, y = 0.0f, z = 0.0f;
        float x1 = x + 4.0f, y1 = y + 5.0f, z1 = z + 3.0f;
        float[][] v = {
            {x,y,z}, {x1,y,z}, {x1,y1,z}, {x,y1,z},
            {x1,y,z1}, {x,y,z1}, {x,y1,z1}, {x1,y1,z1}
        };
        int[][] rects;
        if (!overlay && left) rects = new int[][]{{24,21,27,26},{16,21,20,26},{20,17,24,21},{20,25,24,27},{20,21,24,26}};
        else if (!overlay) rects = new int[][]{{28,21,32,26},{21,21,24,26},{24,17,28,21},{24,25,28,27},{24,21,28,26}};
        else if (left) rects = new int[][]{{0,0,0,0},{17,37,20,42},{20,34,24,37},{20,41,24,44},{20,37,24,42}};
        else rects = new int[][]{{28,37,31,42},{0,0,0,0},{24,34,28,37},{24,41,28,44},{24,37,28,42}};

        int[][][] faces = {
            {{4,0,1,5}}, {{7,3,6,2}}, {{4,3,7,0}}, {{1,2,6,5}}, {{0,7,2,1}}
        };
        float[][] normals = {{1,0,0},{-1,0,0},{0,-1,0},{0,1,0},{0,0,-1}};
        MatrixStack.Entry entry = matrices.peek();
        for (int face = 0; face < 5; face++) {
            int[] uv = rects[face];
            if (uv[0] == uv[2] && uv[1] == uv[3]) continue;
            int[] indices = faces[face][0];
            for (int corner = 0; corner < 4; corner++) {
                float u = (corner == 0 || corner == 3 ? uv[2] : uv[0]) / 64.0f;
                float vv = (corner == 0 || corner == 1 ? uv[1] : uv[3]) / 64.0f;
                float[] p = v[indices[corner]];
                consumer.vertex(entry.getModel(), p[0] / 16.0f, p[1] / 16.0f, p[2] / 16.0f)
                    .color(255,255,255,255).texture(u,vv).overlay(OverlayTexture.DEFAULT_UV)
                    .light(light).normal(entry.getNormal(), normals[face][0], normals[face][1], normals[face][2]).next();
            }
        }
    }
}
