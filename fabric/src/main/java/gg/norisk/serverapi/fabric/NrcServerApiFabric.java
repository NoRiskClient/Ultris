package gg.norisk.serverapi.fabric;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.Platform;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.S2CPlayChannelEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

public final class NrcServerApiFabric implements DedicatedServerModInitializer, Platform {

    private static final Logger LOGGER = LoggerFactory.getLogger("nrc-server-api");
    private static final Identifier CHANNEL = Identifier.parse(NoRiskServerApi.CHANNEL);

    public record RawPayload(byte[] data) implements CustomPacketPayload {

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

    private MinecraftServer server;
    private NoRiskServerApi api;

    @Override
    public void onInitializeServer() {
        PayloadTypeRegistry.playS2C().register(RawPayload.TYPE, RawPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(RawPayload.TYPE, RawPayload.CODEC);
        api = NoRiskServerApi.init(this);
        ServerLifecycleEvents.SERVER_STARTING.register(s -> server = s);
        S2CPlayChannelEvents.REGISTER.register((handler, sender, s, channels) -> {
            if (channels.contains(CHANNEL)) {
                api.handleChannelRegistered(handler.getPlayer().getUUID());
            }
        });
        ServerPlayNetworking.registerGlobalReceiver(RawPayload.TYPE, (payload, context) ->
                api.handleMessage(context.player().getUUID(), payload.data()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, s) -> api.handleQuit(handler.getPlayer().getUUID()));
    }

    @Override
    public void send(UUID uuid, byte[] data) {
        if (server == null) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player != null) {
            ServerPlayNetworking.send(player, new RawPayload(data));
        }
    }

    @Override
    public void warn(String message) {
        LOGGER.warn(message);
    }
}
