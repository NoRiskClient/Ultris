package gg.norisk.serverapi.bukkit.internal.listener;

import gg.norisk.serverapi.NoRiskServerApi;
import lombok.NonNull;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

public final class IncomingMessageListener implements PluginMessageListener {

    private final NoRiskServerApi api;

    public IncomingMessageListener(@NonNull NoRiskServerApi api) {
        this.api = api;
    }

    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, byte @NotNull [] message) {
        if (NoRiskServerApi.CHANNEL.equals(channel)) {
            api.handleMessage(player.getUniqueId(), message);
        }
    }
}
