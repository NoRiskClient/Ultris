package gg.norisk.serverapi.neoforge;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.Platform;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod(value = "nrc_server_api", dist = Dist.DEDICATED_SERVER)
public final class NrcServerApiNeoForge implements Platform {

    private static final Logger LOGGER = LoggerFactory.getLogger("nrc-server-api");
    private static final Identifier CHANNEL = Identifier.parse(NoRiskServerApi.CHANNEL);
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

    public NrcServerApiNeoForge(IEventBus modBus) {
        modBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::onLogin);
        NeoForge.EVENT_BUS.addListener(this::onLogout);
        NeoForge.EVENT_BUS.addListener(this::onTick);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(String.valueOf(NoRiskServerApi.PROTOCOL_VERSION))
                .optional()
                .playBidirectional(RawPayload.TYPE, RawPayload.CODEC, (payload, context) -> {
                    if (context.player() instanceof ServerPlayer player) {
                        api.handleMessage(player.getUUID(), payload.data());
                    }
                });
    }

    private void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        awaitingChannel.put(event.getEntity().getUUID(), CHANNEL_WAIT_TICKS);
    }

    private void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        awaitingChannel.remove(event.getEntity().getUUID());
        api.handleQuit(event.getEntity().getUUID());
    }

    private void onTick(ServerTickEvent.Post event) {
        if (awaitingChannel.isEmpty()) {
            return;
        }
        awaitingChannel.entrySet().removeIf(entry -> {
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null || entry.getValue() <= 0) {
                return true;
            }
            if (NetworkRegistry.hasChannel(player.connection, CHANNEL)) {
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
        if (player != null && NetworkRegistry.hasChannel(player.connection, CHANNEL)) {
            PacketDistributor.sendToPlayer(player, new RawPayload(data));
        }
    }

    @Override
    public void warn(String message) {
        LOGGER.warn(message);
    }
}
