package gg.norisk.ultris.bungeecord;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.bungeecord.internal.BungeePlatform;
import gg.norisk.ultris.bungeecord.internal.UltrisBungeeApiImpl;
import gg.norisk.ultris.bungeecord.internal.listener.DisconnectListener;
import gg.norisk.ultris.bungeecord.internal.listener.PluginMessageListener;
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
