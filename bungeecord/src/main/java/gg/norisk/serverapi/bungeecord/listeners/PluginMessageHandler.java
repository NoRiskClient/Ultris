package gg.norisk.serverapi.bungeecord.listeners;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import gg.norisk.serverapi.NoRiskServerApi;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

@RequiredArgsConstructor
public class PluginMessageHandler implements Listener {

    private final NoRiskServerApi api;

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!(event.getSender() instanceof ProxiedPlayer player)) {
            return;
        }

        String tag = event.getTag();

        if (NoRiskServerApi.CHANNEL.equals(tag)) {
            api.handleMessage(player.getUniqueId(), event.getData());
            return;
        }

        if ("minecraft:register".equals(tag) || "REGISTER".equals(tag)) {
            String[] channels = new String(event.getData(), StandardCharsets.UTF_8).split("\0");
            if (Arrays.asList(channels).contains(NoRiskServerApi.CHANNEL)) {
                api.handleChannelRegistered(player.getUniqueId());
            }
        }
    }
}
