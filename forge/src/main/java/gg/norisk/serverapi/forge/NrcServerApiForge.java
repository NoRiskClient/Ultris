package gg.norisk.serverapi.forge;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.Platform;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod("nrc_server_api")
public final class NrcServerApiForge implements Platform {

    private static final Logger LOGGER = LoggerFactory.getLogger("nrc-server-api");
    private static final ResourceLocation CHANNEL = ResourceLocation.parse(NoRiskServerApi.CHANNEL);
    private static final int CHANNEL_WAIT_TICKS = 20 * 10;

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

    private final NoRiskServerApi api = NoRiskServerApi.init(this);
    private final Map<UUID, Integer> awaitingChannel = new ConcurrentHashMap<>();
    private final Channel<RawPayload> channel = ChannelBuilder.named(CHANNEL)
            .optional()
            .networkProtocolVersion(NoRiskServerApi.PROTOCOL_VERSION)
            .payloadChannel()
            .play()
            .bidirectional()
            .add(RawPayload.TYPE, RawPayload.CODEC, (payload, context) -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    api.handleMessage(player.getUUID(), payload.data());
                }
                context.setPacketHandled(true);
            })
            .build();

    public NrcServerApiForge() {
        MinecraftForge.EVENT_BUS.addListener(this::onLogin);
        MinecraftForge.EVENT_BUS.addListener(this::onLogout);
        MinecraftForge.EVENT_BUS.addListener(this::onTick);
    }

    private void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        awaitingChannel.put(event.getEntity().getUUID(), CHANNEL_WAIT_TICKS);
    }

    private void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        awaitingChannel.remove(event.getEntity().getUUID());
        api.handleQuit(event.getEntity().getUUID());
    }

    private void onTick(TickEvent.ServerTickEvent.Post event) {
        if (awaitingChannel.isEmpty()) {
            return;
        }
        awaitingChannel.entrySet().removeIf(entry -> {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null || entry.getValue() <= 0) {
                return true;
            }
            if (channel.isRemotePresent(player.connection.getConnection())) {
                api.handleChannelRegistered(entry.getKey());
                return true;
            }
            entry.setValue(entry.getValue() - 1);
            return false;
        });
    }

    @Override
    public void send(UUID uuid, byte[] data) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player != null && channel.isRemotePresent(player.connection.getConnection())) {
            channel.send(new RawPayload(data), PacketDistributor.PLAYER.with(player));
        }
    }

    @Override
    public void warn(String message) {
        LOGGER.warn(message);
    }
}
