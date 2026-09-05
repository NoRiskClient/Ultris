package gg.norisk.serverapi.bukkit;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.Platform;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRegisterChannelEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public final class NrcServerApiBukkit extends JavaPlugin implements Listener, PluginMessageListener, Platform {

    private NoRiskServerApi api;

    @Override
    public void onEnable() {
        api = NoRiskServerApi.init(this);
        getServer().getMessenger().registerOutgoingPluginChannel(this, NoRiskServerApi.CHANNEL);
        getServer().getMessenger().registerIncomingPluginChannel(this, NoRiskServerApi.CHANNEL, this);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void send(UUID uuid, byte[] data) {
        Player player = getServer().getPlayer(uuid);
        if (player != null) {
            player.sendPluginMessage(this, NoRiskServerApi.CHANNEL, data);
        }
    }

    @Override
    public void warn(String message) {
        getLogger().warning(message);
    }

    @EventHandler
    public void onChannelRegister(PlayerRegisterChannelEvent event) {
        if (NoRiskServerApi.CHANNEL.equals(event.getChannel())) {
            api.handleChannelRegistered(event.getPlayer().getUniqueId());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        api.handleQuit(event.getPlayer().getUniqueId());
    }

    @Override
    public void onPluginMessageReceived(@NotNull String channel, @NotNull Player player, byte @NotNull [] message) {
        if (NoRiskServerApi.CHANNEL.equals(channel)) {
            api.handleMessage(player.getUniqueId(), message);
        }
    }
}
