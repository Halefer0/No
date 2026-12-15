package com.wildfire.main.physics;

import com.wildfire.main.config.PlayerGenderConfig;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lightweight spring-damper port of the 5.0 breast movement core.
 * This first 1.17.1 pass covers translation, jumping and body-yaw motion;
 * vehicle/arm-swing special cases are intentionally kept for later.
 */
public final class BreastPhysicsSimulator {
    private static final Map<UUID, Pair> STATES = new ConcurrentHashMap<>();
    private BreastPhysicsSimulator() {}

    public static void tick(ClientWorld world) {
        Set<UUID> active = new HashSet<>();
        for (AbstractClientPlayerEntity player : world.getPlayers()) {
            UUID id = player.getUuid();
            active.add(id);
            PlayerGenderConfig config = PlayerGenderConfig.load(id);
            Pair pair = STATES.computeIfAbsent(id, ignored -> new Pair(id.hashCode()));
            if (config.breastPhysics && config.gender == 0 && config.bustSize > 0.02f) {
                pair.left.tick(player, config, -1);
                pair.right.tick(player, config, 1);
            } else {
                pair.left.reset(player);
                pair.right.reset(player);
            }
        }
        STATES.keySet().removeIf(id -> !active.contains(id));
    }

    public static Pose get(UUID playerId, boolean left, float tickDelta) {
        Pair pair = STATES.get(playerId);
        if (pair == null) return Pose.ZERO;
        return (left ? pair.left : pair.right).interpolate(tickDelta);
    }

    public static void clear() { STATES.clear(); }

    public static final class Pose {
        public static final Pose ZERO = new Pose(0, 0, 0, 0);
        public final float x, y, rotation, size;
        private Pose(float x, float y, float rotation, float size) {
            this.x = x; this.y = y; this.rotation = rotation; this.size = size;
        }
    }

    private static final class Pair {
        final State left, right;
        Pair(int seed) { left = new State(seed ^ 0x5f356495); right = new State(seed ^ 0x2a3b4c5d); }
    }

    private static final class State {
        float bounceX, targetX, velocityX, x, preX;
        float bounceY, targetY, velocityY, y, preY;
        float bounceRotation, targetRotation, rotationVelocity, rotation, preRotation;
        float previousYaw, previousVerticalVelocity;
        Vec3d previousPosition;
        int randomSign;

        State(int seed) { randomSign = (seed & 1) == 0 ? -1 : 1; }

        void reset(AbstractClientPlayerEntity player) {
            previousPosition = player.getPos();
            previousYaw = player.getYaw();
            bounceX = targetX = velocityX = x = preX = 0;
            bounceY = targetY = velocityY = y = preY = 0;
            bounceRotation = targetRotation = rotationVelocity = rotation = preRotation = 0;
            previousVerticalVelocity = player.getVelocity().y;
        }

        void tick(AbstractClientPlayerEntity player, PlayerGenderConfig config, int side) {
            preX = x; preY = y; preRotation = rotation;
            Vec3d currentPosition = player.getPos();
            if (previousPosition == null) {
                previousPosition = currentPosition;
                previousYaw = player.getYaw();
                previousVerticalVelocity = player.getVelocity().y;
                return;
            }

            Vec3d motion = currentPosition.subtract(previousPosition);
            previousPosition = currentPosition;
            float yawDelta = MathHelper.wrapDegrees(player.getYaw() - previousYaw);
            previousYaw = player.getYaw();
            double verticalVelocity = player.getVelocity().y;
            if ((previousVerticalVelocity <= 0 && verticalVelocity > 0)
                || (previousVerticalVelocity < 0 && verticalVelocity == 0)) {
                randomSign = -randomSign;
            }
            previousVerticalVelocity = (float) verticalVelocity;

            float bust = config.bustSize;
            float breastWeight = bust * 1.25f;
            float bounceIntensity = bust * 3.0f * Math.round(config.bounceMultiplier * 300.0f) / 100.0f;
            float bodyTurn = -(yawDelta / 15.0f) * bounceIntensity;

            targetY = (float) motion.y * bounceIntensity + breastWeight;
            targetRotation = bodyTurn + (float) motion.y * bounceIntensity * randomSign;
            targetX = -bodyTurn / 10.0f;

            double horizontalSpeed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            float gait = (float) Math.cos(player.age * 0.6662f + Math.PI)
                * 0.25f * Math.min(1.0f, (float) horizontalSpeed * 4.0f);
            targetY += gait;
            targetX += side * (float) motion.x * bounceIntensity * 0.12f;

            float percent = MathHelper.clamp(config.floppyMultiplier, 0.25f, 1.0f);
            float bounceAmount = MathHelper.clamp(0.45f * (1.0f - percent) + 0.15f, 0.15f, 0.6f);
            float delta = 2.25f - bounceAmount;
            targetY = MathHelper.clamp(targetY, -1.5f, 2.5f);
            targetRotation = MathHelper.clamp(targetRotation, -25.0f, 25.0f);
            targetX = MathHelper.clamp(targetX, -1.0f, 1.0f);

            velocityY = MathHelper.lerp(bounceAmount, velocityY, (targetY - bounceY) * delta);
            bounceY += velocityY * percent * 1.1625f;
            velocityX = MathHelper.lerp(bounceAmount, velocityX, (targetX - bounceX) * delta);
            bounceX += velocityX * percent;
            rotationVelocity = MathHelper.lerp(bounceAmount, rotationVelocity, (targetRotation - bounceRotation) * delta);
            bounceRotation += rotationVelocity * percent;

            x = bounceX;
            y = MathHelper.clamp(bounceY, -0.5f, 1.5f);
            rotation = bounceRotation;
            if (bounceY > 1.5f) velocityY = 0;
        }

        Pose interpolate(float tickDelta) {
            return new Pose(
                MathHelper.lerp(tickDelta, preX, x),
                MathHelper.lerp(tickDelta, preY, y),
                MathHelper.lerp(tickDelta, preRotation, rotation),
                1.0f
            );
        }
    }
}
