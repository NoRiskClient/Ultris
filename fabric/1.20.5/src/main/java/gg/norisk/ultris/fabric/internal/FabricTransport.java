package gg.norisk.ultris.fabric.internal;

import gg.norisk.ultris.UltrisApi;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class FabricTransport {

    private FabricTransport() {
    }

    public static void register(UltrisApi api) {
        PayloadTypeRegistry.playS2C().register(RawPayload.TYPE, RawPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RawPayload.TYPE, RawPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(RawPayload.TYPE, (payload, context) ->
                api.handleMessage(context.player().getUUID(), payload.data()));
    }

    public static void send(ServerPlayer player, byte[] data) {
        ServerPlayNetworking.send(player, new RawPayload(data));
    }
}
