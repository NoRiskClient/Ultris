package gg.norisk.serverapi.bungeecord;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.bungeecord.internal.BungeePlatform;
import gg.norisk.serverapi.bungeecord.internal.NoRiskBungeeApiImpl;
import gg.norisk.serverapi.bungeecord.internal.listener.DisconnectListener;
import gg.norisk.serverapi.bungeecord.internal.listener.PluginMessageListener;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.md_5.bungee.api.plugin.Plugin;

@Getter
@Accessors(fluent = true)
public final class NrcServerApiBungee extends Plugin {

    private NoRiskServerApi coreApi;
    private NoRiskBungeeApi api;

    @Override
    public void onEnable() {
        coreApi = NoRiskServerApi.create(new BungeePlatform(getProxy()));
        api = NoRiskBungeeApiImpl.create(coreApi);

        getProxy().registerChannel(NoRiskServerApi.CHANNEL);
        getProxy().getPluginManager().registerListener(this, new PluginMessageListener(coreApi));
        getProxy().getPluginManager().registerListener(this, new DisconnectListener(coreApi));
    }

    @Override
    public void onDisable() {
        getProxy().unregisterChannel(NoRiskServerApi.CHANNEL);
        getProxy().getPluginManager().unregisterListeners(this);
    }
}
