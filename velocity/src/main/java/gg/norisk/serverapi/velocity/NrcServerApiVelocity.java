package gg.norisk.serverapi.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.velocity.internal.NoRiskVelocityApiImpl;
import gg.norisk.serverapi.velocity.internal.VelocityPlatform;
import gg.norisk.serverapi.velocity.internal.listener.DisconnectListener;
import gg.norisk.serverapi.velocity.internal.listener.PluginMessageListener;
import lombok.Getter;
import lombok.experimental.Accessors;

@Plugin(id = "nrc-server-api", name = "NoRiskClient Server API", version = "1.0.0", authors = {"S42yt", "MrKavatch", "NoRiskClient"})
@Getter
@Accessors(fluent = true)
public final class NrcServerApiVelocity {

    public static final MinecraftChannelIdentifier CHANNEL = MinecraftChannelIdentifier.from(NoRiskServerApi.CHANNEL);

    private final ProxyServer server;
    private NoRiskServerApi coreApi;
    private NoRiskVelocityApi api;

    @Inject
    public NrcServerApiVelocity(ProxyServer server) {
        this.server = server;
    }

    @Subscribe
    public void onInit(ProxyInitializeEvent event) {
        server.getChannelRegistrar().register(CHANNEL);
        coreApi = NoRiskServerApi.create(new VelocityPlatform(server, CHANNEL));
        api = NoRiskVelocityApiImpl.create(coreApi, server);
        server.getEventManager().register(this, new PluginMessageListener(coreApi, CHANNEL));
        server.getEventManager().register(this, new DisconnectListener(coreApi));
    }

    @Subscribe
    public void onShutdown(ProxyShutdownEvent event) {
        server.getChannelRegistrar().unregister(CHANNEL);
    }
}
