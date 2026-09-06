package gg.norisk.serverapi.fabric.internal;

import gg.norisk.serverapi.Platform;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

@Getter
@Setter
@Accessors(fluent = true)
public final class FabricPlatform implements Platform {

    private volatile MinecraftServer server;

    @Override
    public void send(UUID uuid, byte[] data) {
        MinecraftServer current = server;
        if (current == null || uuid == null || data == null) {
            return;
        }
        ServerPlayer player = current.getPlayerList().getPlayer(uuid);
        if (player != null) {
            ServerPlayNetworking.send(player, new RawPayload(data));
        }
    }
}
