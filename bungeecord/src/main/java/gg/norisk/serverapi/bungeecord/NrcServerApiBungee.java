package gg.norisk.serverapi.bungeecord;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.bungeecord.internal.NoRiskBungeeApiImpl;
import gg.norisk.serverapi.bungeecord.listeners.DisconnectHandler;
import gg.norisk.serverapi.bungeecord.listeners.PluginMessageHandler;
import net.md_5.bungee.api.plugin.Plugin;

public final class NrcServerApiBungee extends Plugin {

    @Override
    public void onEnable() {
        NoRiskServerApi api = NoRiskServerApi.create(new BungeePlatform(getProxy().getLogger()));
        NoRiskBungeeApiImpl.create(api);

        getProxy().registerChannel(NoRiskServerApi.CHANNEL);
        getProxy().getPluginManager().registerListener(this, new PluginMessageHandler(api));
        getProxy().getPluginManager().registerListener(this, new DisconnectHandler(api));
    }
}
