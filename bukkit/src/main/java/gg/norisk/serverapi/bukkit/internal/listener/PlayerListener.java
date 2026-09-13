package gg.norisk.serverapi.bukkit.internal.listener;

import gg.norisk.serverapi.NoRiskServerApi;
import lombok.NonNull;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRegisterChannelEvent;

public final class PlayerListener implements Listener {

    private final NoRiskServerApi api;

    public PlayerListener(@NonNull NoRiskServerApi api) {
        this.api = api;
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
}
