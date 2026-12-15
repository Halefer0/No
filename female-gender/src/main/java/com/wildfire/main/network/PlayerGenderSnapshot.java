package com.wildfire.main.network;

import com.wildfire.main.config.PlayerGenderConfig;
import net.minecraft.network.PacketByteBuf;
import java.util.UUID;

/** Small, validated network snapshot of one player's visible gender settings. */
public final class PlayerGenderSnapshot {
    public final UUID playerId;
    public final int gender;
    public final float bustSize, offsetX, offsetY, offsetZ, cleavage, voicePitch, bounceMultiplier, floppyMultiplier;
    public final boolean breastPhysics, showInArmor, uniboob, hurtSounds;

    public PlayerGenderSnapshot(UUID playerId, int gender, float bustSize, float offsetX, float offsetY, float offsetZ,
                                float cleavage, float voicePitch, float bounceMultiplier, float floppyMultiplier,
                                boolean breastPhysics, boolean showInArmor, boolean uniboob, boolean hurtSounds) {
        this.playerId = playerId;
        this.gender = Math.max(0, Math.min(2, gender));
        this.bustSize = bounded(bustSize, 0, 100, 0.6f);
        this.offsetX = bounded(offsetX, -100, 100, 0);
        this.offsetY = bounded(offsetY, -100, 100, -0.2f);
        this.offsetZ = bounded(offsetZ, -100, 100, 0);
        this.cleavage = bounded(cleavage, 0, 1, 0.05f);
        this.voicePitch = bounded(voicePitch, 0.01f, 10, 1);
        this.bounceMultiplier = bounded(bounceMultiplier, 0, 100, 0.3328767f);
        this.floppyMultiplier = bounded(floppyMultiplier, 0.25f, 100, 0.75f);
        this.breastPhysics = breastPhysics;
        this.showInArmor = showInArmor;
        this.uniboob = uniboob;
        this.hurtSounds = hurtSounds;
    }

    private static float bounded(float v, float min, float max, float fallback) {
        return Float.isFinite(v) ? Math.max(min, Math.min(max, v)) : fallback;
    }

    public static PlayerGenderSnapshot from(PlayerGenderConfig c) {
        return new PlayerGenderSnapshot(c.getPlayerId(), c.gender, c.bustSize, c.offsetX, c.offsetY, c.offsetZ,
            c.cleavage, c.voicePitch, c.bounceMultiplier, c.floppyMultiplier,
            c.breastPhysics, c.showInArmor, c.uniboob, c.hurtSounds);
    }

    public void write(PacketByteBuf buf) {
        buf.writeUuid(playerId);
        buf.writeInt(gender);
        buf.writeFloat(bustSize); buf.writeFloat(offsetX); buf.writeFloat(offsetY); buf.writeFloat(offsetZ);
        buf.writeFloat(cleavage); buf.writeFloat(voicePitch); buf.writeFloat(bounceMultiplier); buf.writeFloat(floppyMultiplier);
        buf.writeBoolean(breastPhysics); buf.writeBoolean(showInArmor); buf.writeBoolean(uniboob); buf.writeBoolean(hurtSounds);
    }

    public static PlayerGenderSnapshot read(PacketByteBuf buf) {
        return new PlayerGenderSnapshot(buf.readUuid(), buf.readInt(),
            buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
            buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
            buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }
}
