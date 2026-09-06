package gg.norisk.serverapi.neoforge.internal.listener;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.neoforge.internal.RawPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.Objects;

public final class PayloadListener {

    private final NoRiskServerApi api;

    public PayloadListener(NoRiskServerApi api) {
        this.api = Objects.requireNonNull(api, "api");
    }

    @SubscribeEvent
    public void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(String.valueOf(NoRiskServerApi.PROTOCOL_VERSION))
                .optional()
                .playBidirectional(RawPayload.TYPE, RawPayload.CODEC, (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        api.handleMessage(player.getUUID(), payload.data());
                    }
                });
    }
}
