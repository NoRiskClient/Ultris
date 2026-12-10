package gg.norisk.serverapi.forge.internal;

import gg.norisk.serverapi.Platform;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.UUID;

@RequiredArgsConstructor
public final class ForgePlatform implements Platform {

    private final Channel<CustomPacketPayload> channel;

    @Override
    public void send(UUID uuid, byte[] data) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || uuid == null || data == null) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player != null && channel.isRemotePresent(player.connection.getConnection())) {
            channel.send(new RawPayload(data), PacketDistributor.PLAYER.with(player));
        }
    }
}
