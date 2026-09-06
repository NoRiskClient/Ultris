package gg.norisk.serverapi.forge.internal.listener;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.forge.internal.RawPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.Channel;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerListener {

    private static final int CHANNEL_WAIT_TICKS = 20 * 10;

    private final NoRiskServerApi api;
    private final Channel<RawPayload> channel;
    private final Map<UUID, Integer> awaitingChannel = new ConcurrentHashMap<>();

    public PlayerListener(NoRiskServerApi api, Channel<RawPayload> channel) {
        this.api = Objects.requireNonNull(api, "api");
        this.channel = Objects.requireNonNull(channel, "channel");
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        awaitingChannel.put(event.getEntity().getUUID(), CHANNEL_WAIT_TICKS);
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        awaitingChannel.remove(event.getEntity().getUUID());
        api.handleQuit(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent.Post event) {
        if (awaitingChannel.isEmpty()) {
            return;
        }
        awaitingChannel.entrySet().removeIf(entry -> {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null || entry.getValue() <= 0) {
                return true;
            }
            if (channel.isRemotePresent(player.connection.getConnection())) {
                api.handleChannelRegistered(entry.getKey());
                return true;
            }
            entry.setValue(entry.getValue() - 1);
            return false;
        });
    }
}
