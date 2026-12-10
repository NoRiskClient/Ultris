package gg.norisk.serverapi.forge.internal;

import gg.norisk.serverapi.UltrisApi;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;

import java.util.function.Supplier;

public final class ForgeChannel {

    private ForgeChannel() {
    }

    public static Channel<CustomPacketPayload> create(Supplier<UltrisApi> api) {
        return ChannelBuilder.named(RawPayload.CHANNEL)
                .optional()
                .networkProtocolVersion(UltrisApi.PROTOCOL_VERSION)
                .payloadChannel()
                .play()
                .bidirectional()
                .add(RawPayload.TYPE, RawPayload.CODEC, (payload, context) -> {
                    ServerPlayer player = context.getSender();
                    UltrisApi current = api.get();
                    if (player != null && current != null) {
                        current.handleMessage(player.getUUID(), payload.data());
                    }
                    context.setPacketHandled(true);
                })
                .build();
    }
}
