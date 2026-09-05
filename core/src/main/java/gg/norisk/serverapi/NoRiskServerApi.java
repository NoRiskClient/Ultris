package gg.norisk.serverapi;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.PacketCodec;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.packet.s2c.HandshakePacket;
import gg.norisk.serverapi.packet.s2c.OutdatedProtocolPacket;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class NoRiskServerApi {

    public static final String CHANNEL = "nrc:server_api";
    public static final int PROTOCOL_VERSION = 1;
    public static final List<Integer> SUPPORTED_PROTOCOL_VERSIONS = List.of(PROTOCOL_VERSION);
    public static final String API_VERSION = PROTOCOL_VERSION + ".0.0";
    public static final long REQUEST_TIMEOUT_SECONDS = 30;

    private static volatile NoRiskServerApi instance;

    private final Platform platform;
    private final Map<UUID, NrcPlayer> players = new ConcurrentHashMap<>();
    private final Map<String, CompletableFuture<Packet>> pendingRequests = new ConcurrentHashMap<>();
    private final Map<Class<? extends Packet>, List<BiConsumer<NrcPlayer, Packet>>> handlers = new ConcurrentHashMap<>();
    private final List<Consumer<NrcPlayer>> joinHandlers = new CopyOnWriteArrayList<>();
    private final List<Consumer<NrcPlayer>> quitHandlers = new CopyOnWriteArrayList<>();

    private NoRiskServerApi(Platform platform) {
        this.platform = platform;
    }

    public static NoRiskServerApi init(Platform platform) {
        instance = new NoRiskServerApi(platform);
        return instance;
    }

    public static NoRiskServerApi get() {
        NoRiskServerApi api = instance;
        if (api == null) {
            throw new IllegalStateException("NoRiskServerApi not initialized, is the nrc-server-api platform plugin installed?");
        }
        return api;
    }

    public Optional<NrcPlayer> player(UUID uuid) {
        return Optional.ofNullable(players.get(uuid));
    }

    public boolean isNrcPlayer(UUID uuid) {
        return players.containsKey(uuid);
    }

    public Collection<NrcPlayer> players() {
        return Collections.unmodifiableCollection(players.values());
    }

    @SuppressWarnings("unchecked")
    public <T extends Packet> void on(Class<T> packetClass, BiConsumer<NrcPlayer, T> handler) {
        handlers.computeIfAbsent(packetClass, k -> new CopyOnWriteArrayList<>())
                .add((BiConsumer<NrcPlayer, Packet>) handler);
    }

    public void onJoin(Consumer<NrcPlayer> handler) {
        joinHandlers.add(handler);
    }

    public void onQuit(Consumer<NrcPlayer> handler) {
        quitHandlers.add(handler);
    }

    public void handleChannelRegistered(UUID uuid) {
        send(uuid, null, new HandshakePacket(PROTOCOL_VERSION, SUPPORTED_PROTOCOL_VERSIONS, API_VERSION));
    }

    public void handleMessage(UUID uuid, byte[] data) {
        PacketCodec.Envelope envelope;
        try {
            envelope = PacketCodec.decode(data);
        } catch (IOException e) {
            platform.warn("Dropped malformed packet from " + uuid + ": " + e.getMessage());
            return;
        }
        if (envelope.data() instanceof HandshakeResponsePacket handshake) {
            handleHandshake(uuid, handshake);
            return;
        }
        NrcPlayer player = players.get(uuid);
        if (player == null) {
            return;
        }
        if (envelope.id() != null) {
            CompletableFuture<Packet> future = pendingRequests.remove(envelope.id());
            if (future != null) {
                future.complete(envelope.data());
                return;
            }
        }
        dispatch(player, envelope.data());
    }

    public void handleQuit(UUID uuid) {
        NrcPlayer player = players.remove(uuid);
        if (player != null) {
            quitHandlers.forEach(handler -> invoke(() -> handler.accept(player)));
        }
    }

    void send(UUID uuid, String requestId, Packet packet) {
        platform.send(uuid, PacketCodec.encode(requestId, packet));
    }

    @SuppressWarnings("unchecked")
    <R extends Packet> CompletableFuture<R> request(UUID uuid, Packet packet, Class<R> responseClass) {
        String requestId = UUID.randomUUID().toString();
        CompletableFuture<Packet> future = new CompletableFuture<>();
        pendingRequests.put(requestId, future);
        send(uuid, requestId, packet);
        return future.orTimeout(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .whenComplete((r, t) -> pendingRequests.remove(requestId))
                .thenApply(response -> {
                    if (!responseClass.isInstance(response)) {
                        throw new IllegalStateException("Expected " + responseClass.getSimpleName() + " but got " + response.getClass().getSimpleName());
                    }
                    return (R) response;
                });
    }

    private void handleHandshake(UUID uuid, HandshakeResponsePacket handshake) {
        if (!SUPPORTED_PROTOCOL_VERSIONS.contains(handshake.protocolVersion())) {
            String message = "Your NoRisk Client speaks server-api protocol " + handshake.protocolVersion()
                    + " but this server requires " + SUPPORTED_PROTOCOL_VERSIONS + ". Please update your client.";
            send(uuid, null, new OutdatedProtocolPacket(handshake.protocolVersion(), PROTOCOL_VERSION, SUPPORTED_PROTOCOL_VERSIONS, message));
            platform.warn("Rejected " + uuid + " (client " + handshake.clientVersion() + "): unsupported protocol " + handshake.protocolVersion());
            return;
        }
        NrcPlayer player = new NrcPlayer(uuid, handshake, this);
        players.put(uuid, player);
        joinHandlers.forEach(handler -> invoke(() -> handler.accept(player)));
    }

    private void dispatch(NrcPlayer player, Packet packet) {
        List<BiConsumer<NrcPlayer, Packet>> list = handlers.get(packet.getClass());
        if (list != null) {
            list.forEach(handler -> invoke(() -> handler.accept(player, packet)));
        }
    }

    private void invoke(Runnable runnable) {
        try {
            runnable.run();
        } catch (Throwable t) {
            platform.warn("Handler threw " + t);
        }
    }
}
