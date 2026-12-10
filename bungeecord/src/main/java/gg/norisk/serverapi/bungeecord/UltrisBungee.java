package gg.norisk.serverapi.bungeecord;

import gg.norisk.serverapi.UltrisApi;
import gg.norisk.serverapi.bungeecord.internal.BungeePlatform;
import gg.norisk.serverapi.bungeecord.internal.UltrisBungeeApiImpl;
import gg.norisk.serverapi.bungeecord.internal.listener.DisconnectListener;
import gg.norisk.serverapi.bungeecord.internal.listener.PluginMessageListener;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.md_5.bungee.api.plugin.Plugin;

@Getter
@Accessors(fluent = true)
public final class UltrisBungee extends Plugin {

    private UltrisApi coreApi;
    private UltrisBungeeApi api;

    @Override
    public void onEnable() {
        coreApi = UltrisApi.create(new BungeePlatform(getProxy()));
        api = UltrisBungeeApiImpl.create(coreApi);

        getProxy().registerChannel(UltrisApi.CHANNEL);
        getProxy().getPluginManager().registerListener(this, new PluginMessageListener(coreApi));
        getProxy().getPluginManager().registerListener(this, new DisconnectListener(coreApi));
    }

    @Override
    public void onDisable() {
        getProxy().unregisterChannel(UltrisApi.CHANNEL);
        getProxy().getPluginManager().unregisterListeners(this);
    }
}
