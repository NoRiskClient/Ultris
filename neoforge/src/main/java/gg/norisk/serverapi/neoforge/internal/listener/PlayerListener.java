package gg.norisk.serverapi.neoforge.internal.listener;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.neoforge.internal.RawPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerListener {

    private static final int CHANNEL_WAIT_TICKS = 20 * 10;

    private final NoRiskServerApi api;
    private final Map<UUID, Integer> awaitingChannel = new ConcurrentHashMap<>();

    public PlayerListener(NoRiskServerApi api) {
        this.api = Objects.requireNonNull(api, "api");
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
    public void onTick(ServerTickEvent.Post event) {
        if (awaitingChannel.isEmpty()) {
            return;
        }
        awaitingChannel.entrySet().removeIf(entry -> {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null || entry.getValue() <= 0) {
                return true;
            }
            if (NetworkRegistry.hasChannel(player.connection, RawPayload.CHANNEL)) {
                api.handleChannelRegistered(entry.getKey());
                return true;
            }
            entry.setValue(entry.getValue() - 1);
            return false;
        });
    }
}
