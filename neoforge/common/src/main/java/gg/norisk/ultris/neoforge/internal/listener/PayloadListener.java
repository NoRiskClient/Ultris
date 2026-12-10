package gg.norisk.ultris.neoforge.internal.listener;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.neoforge.internal.RawPayload;
import lombok.NonNull;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class PayloadListener {

    private final UltrisApi api;

    public PayloadListener(@NonNull UltrisApi api) {
        this.api = api;
    }

    @SubscribeEvent
    public void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(String.valueOf(UltrisApi.PROTOCOL_VERSION))
                .optional()
                .playBidirectional(RawPayload.TYPE, RawPayload.CODEC, (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        api.handleMessage(player.getUUID(), payload.data());
                    }
                });
    }
}
