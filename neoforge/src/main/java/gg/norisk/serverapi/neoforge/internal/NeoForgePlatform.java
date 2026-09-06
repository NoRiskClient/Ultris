package gg.norisk.serverapi.neoforge.internal;

import gg.norisk.serverapi.Platform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.UUID;

public final class NeoForgePlatform implements Platform {

    @Override
    public void send(UUID uuid, byte[] data) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null || uuid == null || data == null) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player != null && NetworkRegistry.hasChannel(player.connection, RawPayload.CHANNEL)) {
            PacketDistributor.sendToPlayer(player, new RawPayload(data));
        }
    }
}
