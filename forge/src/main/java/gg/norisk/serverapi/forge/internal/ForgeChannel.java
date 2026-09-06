package gg.norisk.serverapi.forge.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;

import java.util.function.Supplier;

public final class ForgeChannel {

    private ForgeChannel() {
    }

    public static Channel<RawPayload> create(Supplier<NoRiskServerApi> api) {
        return ChannelBuilder.named(RawPayload.CHANNEL)
                .optional()
                .networkProtocolVersion(NoRiskServerApi.PROTOCOL_VERSION)
                .payloadChannel()
                .play()
                .bidirectional()
                .add(RawPayload.TYPE, RawPayload.CODEC, (payload, context) -> {
                    ServerPlayer player = context.getSender();
                    NoRiskServerApi current = api.get();
                    if (player != null && current != null) {
                        current.handleMessage(player.getUUID(), payload.data());
                    }
                    context.setPacketHandled(true);
                })
                .build();
    }
}
