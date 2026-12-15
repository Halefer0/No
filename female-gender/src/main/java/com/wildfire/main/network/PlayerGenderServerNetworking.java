package com.wildfire.main.network;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Server-authoritative relay for player appearance settings. */
public final class PlayerGenderServerNetworking {
    public static final Identifier CONFIG_CHANNEL = new Identifier("wildfire_gender", "config_sync");
    private static final Map<UUID, PlayerGenderSnapshot> SNAPSHOTS = new ConcurrentHashMap<>();

    private PlayerGenderServerNetworking() {}

    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(CONFIG_CHANNEL, (server, player, handler, buf, responseSender) -> {
            PlayerGenderSnapshot snapshot = PlayerGenderSnapshot.read(buf);
            if (!player.getUuid().equals(snapshot.playerId)) return;
            server.execute(() -> {
                SNAPSHOTS.put(player.getUuid(), snapshot);
                for (ServerPlayerEntity target : server.getPlayerManager().getPlayerList()) send(target, snapshot);
            });
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            for (PlayerGenderSnapshot snapshot : SNAPSHOTS.values()) send(handler.player, snapshot);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            SNAPSHOTS.remove(handler.player.getUuid()));
    }

    private static void send(ServerPlayerEntity player, PlayerGenderSnapshot snapshot) {
        if (!ServerPlayNetworking.canSend(player, CONFIG_CHANNEL)) return;
        PacketByteBuf buf = PacketByteBufs.create();
        snapshot.write(buf);
        ServerPlayNetworking.send(player, CONFIG_CHANNEL, buf);
    }
}
