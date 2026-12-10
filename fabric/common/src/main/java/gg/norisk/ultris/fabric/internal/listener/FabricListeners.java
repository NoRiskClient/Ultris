package gg.norisk.ultris.fabric.internal.listener;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.fabric.internal.FabricPlatform;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

public final class FabricListeners {

    private FabricListeners() {
    }

    public static void register(UltrisApi api, FabricPlatform platform) {
        ServerLifecycleEvents.SERVER_STARTING.register(platform::server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> platform.server(null));
        S2CPlayChannelEvents.REGISTER.register((handler, sender, server, channels) -> {
            if (channels.stream().anyMatch(channel -> UltrisApi.CHANNEL.equals(channel.toString()))) {
                api.handleChannelRegistered(handler.getPlayer().getUUID());
            }
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> api.handleQuit(handler.getPlayer().getUUID()));
    }
}
