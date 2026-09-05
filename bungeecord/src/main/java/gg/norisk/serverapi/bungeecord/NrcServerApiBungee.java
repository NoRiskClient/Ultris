package gg.norisk.serverapi.bungeecord;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.Platform;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.event.EventHandler;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;

public final class NrcServerApiBungee extends Plugin implements Listener, Platform {

    private NoRiskServerApi api;

    @Override
    public void onEnable() {
        api = NoRiskServerApi.init(this);
        getProxy().registerChannel(NoRiskServerApi.CHANNEL);
        getProxy().getPluginManager().registerListener(this, this);
    }

    @Override
    public void send(UUID uuid, byte[] data) {
        ProxiedPlayer player = getProxy().getPlayer(uuid);
        if (player != null) {
            player.sendData(NoRiskServerApi.CHANNEL, data);
        }
    }

    @Override
    public void warn(String message) {
        getLogger().warning(message);
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!(event.getSender() instanceof ProxiedPlayer player)) {
            return;
        }
        String tag = event.getTag();
        if ("minecraft:register".equals(tag) || "REGISTER".equals(tag)) {
            String[] channels = new String(event.getData(), StandardCharsets.UTF_8).split("\0");
            if (Arrays.asList(channels).contains(NoRiskServerApi.CHANNEL)) {
                api.handleChannelRegistered(player.getUniqueId());
            }
        } else if (NoRiskServerApi.CHANNEL.equals(tag)) {
            api.handleMessage(player.getUniqueId(), event.getData());
        }
    }

    @EventHandler
    public void onDisconnect(PlayerDisconnectEvent event) {
        api.handleQuit(event.getPlayer().getUniqueId());
    }
}
