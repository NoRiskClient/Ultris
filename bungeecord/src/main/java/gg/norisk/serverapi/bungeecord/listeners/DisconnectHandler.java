package gg.norisk.serverapi.bungeecord.listeners;

import lombok.RequiredArgsConstructor;
import gg.norisk.serverapi.NoRiskServerApi;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

@RequiredArgsConstructor
public class DisconnectHandler implements Listener {

    private final NoRiskServerApi api;

    @EventHandler
    public void onDisconnect(PlayerDisconnectEvent event) {
        api.handleQuit(event.getPlayer().getUniqueId());
    }
}
