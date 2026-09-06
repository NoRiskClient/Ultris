package gg.norisk.serverapi.bungeecord.internal.listener;

import gg.norisk.serverapi.NoRiskServerApi;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PluginMessageEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class PluginMessageListener implements Listener {

    private static final String REGISTER_CHANNEL_MODERN = "minecraft:register";
    private static final String REGISTER_CHANNEL_LEGACY = "REGISTER";

    private final NoRiskServerApi api;

    public PluginMessageListener(NoRiskServerApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @EventHandler
    public void onPluginMessage(PluginMessageEvent event) {
        if (!(event.getSender() instanceof ProxiedPlayer player)) {
            return;
        }

        String tag = event.getTag();
        if (tag == null) {
            return;
        }

        byte[] data = event.getData();
        if (data == null) {
            return;
        }

        if (NoRiskServerApi.CHANNEL.equals(tag)) {
            api.handleMessage(player.getUniqueId(), data);
            return;
        }

        if (REGISTER_CHANNEL_MODERN.equals(tag) || REGISTER_CHANNEL_LEGACY.equals(tag)) {
            String[] channels = new String(data, StandardCharsets.UTF_8).split("\0");
            for (String channel : channels) {
                if (NoRiskServerApi.CHANNEL.equals(channel)) {
                    api.handleChannelRegistered(player.getUniqueId());
                    break;
                }
            }
        }
    }
}
