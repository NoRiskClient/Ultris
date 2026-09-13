package gg.norisk.serverapi.velocity.internal.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.event.player.PlayerChannelRegisterEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import gg.norisk.serverapi.NoRiskServerApi;
import lombok.NonNull;

public final class PluginMessageListener {

    private final NoRiskServerApi api;
    private final ChannelIdentifier channel;

    public PluginMessageListener(@NonNull NoRiskServerApi api, @NonNull ChannelIdentifier channel) {
        this.api = api;
        this.channel = channel;
    }

    @Subscribe
    public void onChannelRegister(PlayerChannelRegisterEvent event) {
        boolean registered = event.getChannels().stream().anyMatch(registeredChannel -> channel.getId().equals(registeredChannel.getId()));
        if (registered) {
            api.handleChannelRegistered(event.getPlayer().getUniqueId());
        }
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (channel.equals(event.getIdentifier()) && event.getSource() instanceof Player player) {
            api.handleMessage(player.getUniqueId(), event.getData());
        }
    }
}
