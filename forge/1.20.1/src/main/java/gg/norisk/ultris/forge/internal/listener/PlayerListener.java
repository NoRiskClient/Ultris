package gg.norisk.ultris.forge.internal.listener;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.forge.internal.ForgePlatform;
import gg.norisk.ultris.internal.handshake.ChannelPoller;
import lombok.NonNull;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

public final class PlayerListener {

    private final ChannelPoller poller;
    private final ForgePlatform platform;

    public PlayerListener(@NonNull UltrisApi api, @NonNull ForgePlatform platform) {
        this.poller = new ChannelPoller(api);
        this.platform = platform;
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
    public void onTick(TickEvent.ServerTickEvent event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (event.phase != TickEvent.Phase.END || server == null) {
            return;
        }
        poller.tick(uuid -> {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            return player != null && platform.channelRegistered(player);
        });
    }
}
