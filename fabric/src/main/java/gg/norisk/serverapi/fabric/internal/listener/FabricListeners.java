package gg.norisk.serverapi.fabric.internal.listener;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.fabric.internal.FabricPlatform;
import gg.norisk.serverapi.fabric.internal.RawPayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class FabricListeners {

    private FabricListeners() {
    }

    public static void register(NoRiskServerApi api, FabricPlatform platform) {
        ServerLifecycleEvents.SERVER_STARTING.register(platform::server);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> platform.server(null));
        S2CPlayChannelEvents.REGISTER.register((handler, sender, server, channels) -> {
            if (channels.contains(RawPayload.CHANNEL)) {
                api.handleChannelRegistered(handler.getPlayer().getUUID());
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(RawPayload.TYPE, (payload, context) ->
                api.handleMessage(context.player().getUUID(), payload.data()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> api.handleQuit(handler.getPlayer().getUUID()));
    }
}
