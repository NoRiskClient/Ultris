package gg.norisk.serverapi.fabric.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RawPayload(byte[] data) implements CustomPacketPayload {

    public static final Identifier CHANNEL = Identifier.parse(NoRiskServerApi.CHANNEL);
    public static final Type<RawPayload> TYPE = new Type<>(CHANNEL);
    public static final StreamCodec<FriendlyByteBuf, RawPayload> CODEC = CustomPacketPayload.codec(
            (payload, buf) -> buf.writeBytes(payload.data),
            buf -> {
                byte[] bytes = new byte[buf.readableBytes()];
                buf.readBytes(bytes);
                return new RawPayload(bytes);
            });

    public static void registerTypes() {
        PayloadTypeRegistry.playS2C().register(TYPE, CODEC);
        PayloadTypeRegistry.playC2S().register(TYPE, CODEC);
    }

    @Override
    public Type<RawPayload> type() {
        return TYPE;
    }
}
