package com.femaleform.physics;

import net.minecraft.client.network.ClientPlayerEntity;

/**
 * Small damped tissue response used as a deformation input to the body mesh.
 * Values are in model pixels and are applied to the surface, not to body parts.
 */
public final class BodyDynamics {
    private static float chest, buttocks, thigh;
    private static float chestVelocity, buttVelocity, thighVelocity;
    private static float lastHorizontal;
    private static int ticks;
    private BodyDynamics() {}

    public static void tick(ClientPlayerEntity player) {
        if (player == null) {
            chest=buttocks=thigh=0F;
            chestVelocity=buttVelocity=thighVelocity=lastHorizontal=0F;
            return;
        }
        double vx=player.getVelocity().x, vz=player.getVelocity().z;
        float horizontal=(float)Math.sqrt(vx*vx+vz*vz);
        float acceleration=horizontal-lastHorizontal;
        lastHorizontal=horizontal;
        float vertical=(float)player.getVelocity().y;
        float gait=(float)Math.sin(++ticks*0.72F)*Math.min(1F,horizontal*3F);
        springChest(clamp(gait*0.42F-acceleration*0.72F-vertical*0.16F,-0.72F,0.72F));
        springButt(clamp(-gait*0.48F+acceleration*0.78F+vertical*0.20F,-0.78F,0.78F));
        springThigh(clamp(gait*0.32F+Math.max(0F,-vertical)*0.16F,-0.42F,0.42F));
    }

    private static void springChest(float target) {
        chestVelocity+=(target-chest)*0.24F;
        chestVelocity*=0.72F;
        chest+=chestVelocity;
    }
    private static void springButt(float target) {
        buttVelocity+=(target-buttocks)*0.22F;
        buttVelocity*=0.74F;
        buttocks+=buttVelocity;
    }
    private static void springThigh(float target) {
        thighVelocity+=(target-thigh)*0.28F;
        thighVelocity*=0.70F;
        thigh+=thighVelocity;
    }
    private static float clamp(float v,float min,float max) {
        return Math.max(min,Math.min(max,v));
    }
    public static float chest() { return chest; }
    public static float buttocks() { return buttocks; }
    public static float thigh() { return thigh; }
}
