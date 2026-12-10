package gg.norisk.ultris.bukkit.internal.listener;

import gg.norisk.ultris.UltrisApi;
import lombok.NonNull;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

public final class IncomingMessageListener implements PluginMessageListener {

    private final UltrisApi api;

    public IncomingMessageListener(@NonNull UltrisApi api) {
        this.api = api;
    }

    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, byte @NotNull [] message) {
        if (UltrisApi.CHANNEL.equals(channel)) {
            api.handleMessage(player.getUniqueId(), message);
        }
    }
}
