package gg.norisk.serverapi.bukkit.internal.listener;

import gg.norisk.serverapi.NoRiskServerApi;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public final class IncomingMessageListener implements PluginMessageListener {

    private final NoRiskServerApi api;

    public IncomingMessageListener(NoRiskServerApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, byte @NotNull [] message) {
        if (NoRiskServerApi.CHANNEL.equals(channel)) {
            api.handleMessage(player.getUniqueId(), message);
        }
    }
}
