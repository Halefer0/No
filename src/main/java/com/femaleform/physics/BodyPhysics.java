package com.femaleform.physics;

import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Lightweight client-side spring simulation. The state follows player motion,
 * then settles through damped springs; no external physics dependency.
 */
public final class BodyPhysics {
    private static float chest, chestVelocity;
    private static float butt, buttVelocity;
    private static float thigh, thighVelocity;
    private static float impact, impactVelocity;
    private static float lastVertical;
    private static boolean wasGrounded = true;
    private static float walkPhase;

    private BodyPhysics() {}

    public static void tick(ClientPlayerEntity player) {
        if (player == null) {
            reset();
            return;
        }
        double vx = player.getVelocity().x;
        double vz = player.getVelocity().z;
        double vy = player.getVelocity().y;
        float speed = (float)Math.sqrt(vx * vx + vz * vz);
        boolean grounded = player.isOnGround();
        float horizontal = Math.min(1F, speed * 5F);
        walkPhase += horizontal * 0.75F;

        float landing = 0F;
        if (grounded && !wasGrounded && lastVertical < -0.08F) {
            landing = Math.min(1.8F, -lastVertical * 1.7F);
        }
        wasGrounded = grounded;
        lastVertical = (float)vy;

        // Chest reacts more to vertical acceleration and upper-body movement.
        float chestTarget = (float)(-vy * 0.18) + (float)Math.sin(walkPhase * 2F) * horizontal * 0.035F;
        float buttTarget = (float)(-vy * 0.28) + (float)Math.sin(walkPhase * 2F + 0.7F) * horizontal * 0.07F;
        float thighTarget = (float)Math.sin(walkPhase) * horizontal * 0.10F;
        impactVelocity += landing * 0.20F;
        springChest(chestTarget);
        springButt(buttTarget);
        springThigh(thighTarget);
        impact += impactVelocity;
        impactVelocity *= 0.72F;
        impact *= 0.82F;
    }

    private static void springChest(float target) {
        chestVelocity += (target - chest) * 0.34F;
        chestVelocity *= 0.72F;
        chest += chestVelocity;
    }
    private static void springButt(float target) {
        buttVelocity += (target - butt) * 0.30F;
        buttVelocity *= 0.76F;
        butt += buttVelocity;
    }
    private static void springThigh(float target) {
        thighVelocity += (target - thigh) * 0.26F;
        thighVelocity *= 0.74F;
        thigh += thighVelocity;
    }

    public static float chestOffset() { return clamp(chest + impact * 0.10F, -0.65F, 0.65F); }
    public static float buttOffset() { return clamp(butt - impact * 0.20F, -0.85F, 0.85F); }
    public static float thighOffset() { return clamp(thigh + impact * 0.06F, -0.35F, 0.35F); }

    public static void reset() {
        chest = chestVelocity = butt = buttVelocity = thigh = thighVelocity = 0F;
        impact = impactVelocity = lastVertical = walkPhase = 0F;
        wasGrounded = true;
    }
    private static float clamp(float v, float min, float max) {
        return Float.isNaN(v) || Float.isInfinite(v) ? 0F : Math.max(min, Math.min(max, v));
    }
}
