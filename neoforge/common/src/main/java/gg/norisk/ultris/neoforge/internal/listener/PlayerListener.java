package gg.norisk.ultris.neoforge.internal.listener;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.internal.handshake.ChannelPoller;
import gg.norisk.ultris.neoforge.internal.RawPayload;
import lombok.NonNull;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

public final class PlayerListener {

    private final ChannelPoller poller;

    public PlayerListener(@NonNull UltrisApi api) {
        this.poller = new ChannelPoller(api);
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
    public void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        poller.tick(uuid -> {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            return player != null && NetworkRegistry.hasChannel(player.connection, RawPayload.TYPE.id());
        });
    }
}
