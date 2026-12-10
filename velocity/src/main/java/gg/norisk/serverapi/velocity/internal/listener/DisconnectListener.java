package gg.norisk.serverapi.velocity.internal.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import gg.norisk.serverapi.UltrisApi;
import lombok.NonNull;

public final class DisconnectListener {

    private final UltrisApi api;

    public DisconnectListener(@NonNull UltrisApi api) {
        this.api = api;
    }

    @Subscribe
    public void onDisconnect(DisconnectEvent event) {
        api.handleQuit(event.getPlayer().getUniqueId());
    }
}
