package com.wildfire.main.network;

import com.wildfire.main.config.PlayerGenderConfig;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.Identifier;

/** Client receiver and sender for the player appearance sync channel. */
public final class PlayerGenderClientNetworking {
    private PlayerGenderClientNetworking() {}

    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(PlayerGenderServerNetworking.CONFIG_CHANNEL,
            (client, handler, buf, responseSender) -> {
                PlayerGenderSnapshot snapshot = PlayerGenderSnapshot.read(buf);
                client.execute(() -> PlayerGenderConfig.applyNetworkSnapshot(snapshot));
            });
    }

    public static void send(PlayerGenderConfig config) {
        if (config == null || !ClientPlayNetworking.canSend(PlayerGenderServerNetworking.CONFIG_CHANNEL)) return;
        PlayerGenderSnapshot snapshot = PlayerGenderSnapshot.from(config);
        net.minecraft.network.PacketByteBuf buf = PacketByteBufs.create();
        snapshot.write(buf);
        ClientPlayNetworking.send(PlayerGenderServerNetworking.CONFIG_CHANNEL, buf);
    }
}
