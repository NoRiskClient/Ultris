package gg.norisk.serverapi.bungeecord.internal.listener;

import gg.norisk.serverapi.NoRiskServerApi;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

import java.util.Objects;

public final class DisconnectListener implements Listener {

    private final NoRiskServerApi api;

    public DisconnectListener(NoRiskServerApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @EventHandler
    public void onDisconnect(PlayerDisconnectEvent event) {
        ProxiedPlayer player = event.getPlayer();
        if (player != null) {
            api.handleQuit(player.getUniqueId());
        }
    }
}
