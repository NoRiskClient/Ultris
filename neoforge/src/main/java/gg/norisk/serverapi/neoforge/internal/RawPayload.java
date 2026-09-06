package gg.norisk.serverapi.neoforge.internal;

import gg.norisk.serverapi.NoRiskServerApi;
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

    @Override
    public Type<RawPayload> type() {
        return TYPE;
    }
}
