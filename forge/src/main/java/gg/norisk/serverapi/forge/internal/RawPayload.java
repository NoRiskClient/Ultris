package gg.norisk.serverapi.forge.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RawPayload(byte[] data) implements CustomPacketPayload {

    public static final ResourceLocation CHANNEL = ResourceLocation.parse(NoRiskServerApi.CHANNEL);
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
