package gg.norisk.serverapi.velocity.internal.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import gg.norisk.serverapi.NoRiskServerApi;
import lombok.NonNull;

public final class DisconnectListener {

    private final NoRiskServerApi api;

    public DisconnectListener(@NonNull NoRiskServerApi api) {
        this.api = api;
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        api.handleQuit(event.getPlayer().getUniqueId());
    }
}
