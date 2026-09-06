package gg.norisk.serverapi.velocity.internal.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import gg.norisk.serverapi.NoRiskServerApi;

import java.util.Objects;

public final class DisconnectListener {

    private final NoRiskServerApi api;

    public DisconnectListener(NoRiskServerApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        api.handleQuit(event.getPlayer().getUniqueId());
    }
}
