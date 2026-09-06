package gg.norisk.serverapi.bukkit;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.bukkit.internal.BukkitPlatform;
import gg.norisk.serverapi.bukkit.internal.NoRiskBukkitApiImpl;
import gg.norisk.serverapi.bukkit.internal.listener.IncomingMessageListener;
import gg.norisk.serverapi.bukkit.internal.listener.PlayerListener;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.Messenger;

@Getter
@Accessors(fluent = true)
public final class NrcServerApiBukkit extends JavaPlugin {

    private NoRiskServerApi coreApi;
    private NoRiskBukkitApi api;

    @Override
    public void onEnable() {
        coreApi = NoRiskServerApi.create(new BukkitPlatform(this));
        api = NoRiskBukkitApiImpl.create(coreApi);

        Messenger messenger = getServer().getMessenger();
        messenger.registerOutgoingPluginChannel(this, NoRiskServerApi.CHANNEL);
        messenger.registerIncomingPluginChannel(this, NoRiskServerApi.CHANNEL, new IncomingMessageListener(coreApi));
        getServer().getPluginManager().registerEvents(new PlayerListener(coreApi), this);
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterIncomingPluginChannel(this);
        getServer().getMessenger().unregisterOutgoingPluginChannel(this);
        HandlerList.unregisterAll(this);
    }
}
