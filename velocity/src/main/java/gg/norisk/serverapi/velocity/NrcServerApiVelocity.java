package gg.norisk.serverapi.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.event.player.PlayerChannelRegisterEvent;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.Platform;
import org.slf4j.Logger;

import java.util.UUID;

@Plugin(id = "nrc-server-api", name = "NoRiskClient Server API", version = "1.0.0", authors = {"S42yt", "MrKavatch", "NoRiskClient"})
public final class NrcServerApiVelocity implements Platform {

    private static final MinecraftChannelIdentifier CHANNEL = MinecraftChannelIdentifier.from(NoRiskServerApi.CHANNEL);

    private final ProxyServer server;
    private final Logger logger;
    private NoRiskServerApi api;

    @Inject
    public NrcServerApiVelocity(ProxyServer server, Logger logger) {
        this.server = server;
        this.logger = logger;
    }

    @Subscribe
    public void onInit(ProxyInitializeEvent event) {
        server.getChannelRegistrar().register(CHANNEL);
        api = NoRiskServerApi.init(this);
    }

    @Override
    public void send(UUID uuid, byte[] data) {
        server.getPlayer(uuid).ifPresent(player -> player.sendPluginMessage(CHANNEL, data));
    }

    @Override
    public void warn(String message) {
        logger.warn(message);
    }

    @Subscribe
    public void onChannelRegister(PlayerChannelRegisterEvent event) {
        if (event.getChannels().stream().anyMatch(channel -> NoRiskServerApi.CHANNEL.equals(channel.getId()))) {
            api.handleChannelRegistered(event.getPlayer().getUniqueId());
        }
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (CHANNEL.equals(event.getIdentifier()) && event.getSource() instanceof Player player) {
            api.handleMessage(player.getUniqueId(), event.getData());
        }
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        api.handleQuit(event.getPlayer().getUniqueId());
    }
}
