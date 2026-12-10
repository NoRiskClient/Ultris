package gg.norisk.ultris.forge.internal.listener;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.internal.handshake.ChannelPoller;
import lombok.NonNull;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.network.Channel;

public final class PlayerListener {

    private final ChannelPoller poller;
    private final Channel<CustomPacketPayload> channel;

    public PlayerListener(@NonNull UltrisApi api, @NonNull Channel<CustomPacketPayload> channel) {
        this.poller = new ChannelPoller(api);
        this.channel = channel;
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        poller.join(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        poller.quit(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent.Post event) {
        MinecraftServer server = event.server();
        poller.tick(uuid -> {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            return player != null && channel.isRemotePresent(player.connection.getConnection());
        });
    }
}
