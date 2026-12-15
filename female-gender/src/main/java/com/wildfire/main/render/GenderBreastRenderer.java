package com.wildfire.main.render;

import com.wildfire.main.config.PlayerGenderConfig;
import com.wildfire.main.config.OverLimitsBridge;
import com.wildfire.main.armor.GenderArmorConfig;
import com.wildfire.main.physics.BreastPhysicsSimulator;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.util.math.Vec3f;

/** 1.17.1 skin-mapped five-face breast mesh using the default 5.0 UV layout. */
public final class GenderBreastRenderer {
    private GenderBreastRenderer() {}

    public static void render(AbstractClientPlayerEntity player,
                              PlayerEntityModel<AbstractClientPlayerEntity> model,
                              MatrixStack matrices, VertexConsumerProvider consumers, int light, float tickDelta) {
        if (player.isInvisible()) return;
        PlayerGenderConfig config = PlayerGenderConfig.getForRender(player.getUuid());
        if (config.gender != 0) return;
        GenderArmorConfig armor = GenderArmorConfig.resolve(player.getEquippedStack(EquipmentSlot.CHEST));
        boolean chestplateOccupied = armor.coversBreasts();
        if (armor.hideBreasts() || (chestplateOccupied && !config.showInArmor)) return;
        if (chestplateOccupied) return; // The armor feature renderer draws the matching armor-textured mesh.
        boolean bounceEnabled = config.breastPhysics && (!chestplateOccupied || armor.resistance() < 1.0f);

        BreastPhysicsSimulator.Pose leftPose = BreastPhysicsSimulator.get(
            player.getUuid(), true, tickDelta, config.uniboob, config.bustSize);
        float bSize = leftPose.size;
        float breastSize = Math.min(bSize * 1.5f, 0.7f);
        if (bSize > 0.7f) breastSize = bSize;
        if (breastSize < 0.02f) return;
        float zOffset = 0.0625f - bSize * 0.0625f;
        breastSize += Math.abs(bSize - 0.7f);
        float outward = Math.min(Math.round(config.cleavage * 100.0f), 10.0f);

        VertexConsumer base = consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(player.getSkinTexture()));
        matrices.push();
        model.body.rotate(matrices);
        renderSide(player, base, matrices, light, tickDelta, true, false, config, chestplateOccupied, bounceEnabled, zOffset, breastSize, outward);
        renderSide(player, base, matrices, light, tickDelta, false, false, config, chestplateOccupied, bounceEnabled, zOffset, breastSize, outward);
        if (model.jacket.visible) {
            matrices.push();
            matrices.translate(0, 0, -0.015f);
            matrices.scale(1.05f, 1.05f, 1.05f);
            renderSide(player, base, matrices, light, tickDelta, true, true, config, chestplateOccupied, bounceEnabled, zOffset, breastSize, outward);
            renderSide(player, base, matrices, light, tickDelta, false, true, config, chestplateOccupied, bounceEnabled, zOffset, breastSize, outward);
            matrices.pop();
        }
        matrices.pop();
    }
 
    /** Draws the breast mesh with the equipped chest armor's actual texture. */
    public static void renderArmor(AbstractClientPlayerEntity player,
                                   BipedEntityModel<?> model,
                                   MatrixStack matrices, VertexConsumerProvider consumers,
                                   int light, float tickDelta, Identifier armorTexture) {
        if (player.isInvisible()) return;
        PlayerGenderConfig config = PlayerGenderConfig.getForRender(player.getUuid());
        if (config.gender != 0 || !config.showInArmor) return;
        GenderArmorConfig armor = GenderArmorConfig.resolve(player.getEquippedStack(EquipmentSlot.CHEST));
        if (!armor.coversBreasts() || armor.hideBreasts()) return;
        boolean bounceEnabled = config.breastPhysics && armor.resistance() < 1.0f;
        BreastPhysicsSimulator.Pose leftPose = BreastPhysicsSimulator.get(
            player.getUuid(), true, tickDelta, config.uniboob, config.bustSize);
        float bSize = leftPose.size;
        float breastSize = Math.min(bSize * 1.5f, 0.7f);
        if (bSize > 0.7f) breastSize = bSize;
        if (breastSize < 0.02f) return;
        float zOffset = 0.0625f - bSize * 0.0625f;
        breastSize += Math.abs(bSize - 0.7f);
        float outward = Math.min(Math.round(config.cleavage * 100.0f), 10.0f);
        VertexConsumer base = consumers.getBuffer(RenderLayer.getArmorCutoutNoCull(armorTexture));
        matrices.push();
        model.body.rotate(matrices);
        renderSide(player, base, matrices, light, tickDelta, true, false, config, true,
            bounceEnabled, zOffset, breastSize, outward);
        renderSide(player, base, matrices, light, tickDelta, false, false, config, true,
            bounceEnabled, zOffset, breastSize, outward);
        matrices.pop();
    }

    private static void renderSide(AbstractClientPlayerEntity player, VertexConsumer consumer, MatrixStack matrices,
                                   int light, float tickDelta, boolean left, boolean overlay, PlayerGenderConfig config,
                                   boolean chestplateOccupied, boolean bounceEnabled, float zOffset, float breastSize, float outward) {
        matrices.push();
        float overLimitScale = OverLimitsBridge.getScaleFactor(breastSize);
        if (overLimitScale != 1.0f) matrices.scale(overLimitScale, overLimitScale, overLimitScale);
        float sign = left ? -1.0f : 1.0f;
        BreastPhysicsSimulator.Pose physics = BreastPhysicsSimulator.get(
            player.getUuid(), left, tickDelta, config.uniboob, config.bustSize);
        if (bounceEnabled) matrices.translate(physics.x / 32.0f, physics.y / 32.0f, 0);
        float offsetX = Math.round(config.offsetX * 10.0f) / 10.0f;
        float offsetY = -Math.round(config.offsetY * 10.0f) / 10.0f;
        float offsetZ = -Math.round(config.offsetZ * 10.0f) / 10.0f;
        matrices.translate(sign * offsetX * 0.0625f, 0.05625f + offsetY * 0.0625f,
            zOffset - 0.125f + offsetZ * 0.0425f);
        if (!config.uniboob) matrices.translate(sign * 0.125f, 0, 0);
        if (bounceEnabled) matrices.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(physics.rotation));
        if (!config.uniboob) matrices.translate(-sign * 0.125f, 0, 0);

        float rotation = breastSize;
        if (bounceEnabled) {
            matrices.translate(0, -0.035f * breastSize, 0);
            rotation -= physics.y / 12.0f;
        }
        rotation = Math.min(rotation, breastSize + 0.2f);
        rotation = Math.min(rotation, 1.0f);
        if (chestplateOccupied) matrices.translate(0, 0, 0.01f);
        matrices.multiply(Vec3f.POSITIVE_Y.getDegreesQuaternion(left ? outward : -outward));
        matrices.multiply(Vec3f.POSITIVE_X.getDegreesQuaternion(-35.0f * rotation));
        matrices.scale(0.9995f, 1.0f, 1.0f);
        drawFiveFaceBox(consumer, matrices, light, left, overlay);
        matrices.pop();
    }

    private static void drawFiveFaceBox(VertexConsumer consumer, MatrixStack matrices,
                                        int light, boolean left, boolean overlay) {
        float x = left ? -4.0f : 0.0f, y = 0.0f, z = 0.0f;
        float x1 = x + 4.0f, y1 = y + 5.0f, z1 = z + 3.0f;
        // Vertex order matches WildfireModelRenderer.ModelBox in Female Gender 5.0.
        float[][] v = {
            {x1,y,z}, {x1,y1,z}, {x,y1,z}, {x,y,z1},
            {x1,y,z1}, {x1,y1,z1}, {x,y1,z1}, {x,y,z}
        };
        int[][] rects;
        if (!overlay && left) rects = new int[][]{{24,21,27,26},{16,21,20,26},{20,17,24,21},{20,25,24,27},{20,21,24,26}};
        else if (!overlay) rects = new int[][]{{28,21,32,26},{21,21,24,26},{24,17,28,21},{24,25,28,27},{24,21,28,26}};
        else if (left) rects = new int[][]{{0,0,0,0},{17,37,20,42},{20,34,24,37},{20,41,24,44},{20,37,24,42}};
        else rects = new int[][]{{28,37,31,42},{0,0,0,0},{24,34,28,37},{24,41,28,44},{24,37,28,42}};

        int[][] faces = {
            {4,0,1,5}, {7,3,6,2}, {4,3,7,0}, {1,2,6,5}, {0,7,2,1}
        };
        float[][] normals = {{1,0,0},{-1,0,0},{0,-1,0},{0,1,0},{0,0,-1}};
        MatrixStack.Entry entry = matrices.peek();
        for (int face = 0; face < 5; face++) {
            int[] uv = rects[face];
            if (uv[0] == 0 && uv[1] == 0 && uv[2] == 0 && uv[3] == 0) continue;
            int[] indices = faces[face];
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
