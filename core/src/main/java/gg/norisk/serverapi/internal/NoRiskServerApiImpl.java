package gg.norisk.serverapi.internal;

import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.Platform;
import gg.norisk.serverapi.internal.dispatch.PacketDispatcher;
import gg.norisk.serverapi.internal.handshake.HandshakeHandler;
import gg.norisk.serverapi.internal.request.RequestTracker;
import gg.norisk.serverapi.internal.session.SessionManager;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.PacketCodec;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.packet.protocol.ProtocolVersion;

import java.io.IOException;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class NoRiskServerApiImpl implements NoRiskServerApi {
    private static volatile NoRiskServerApiImpl instance;

    private final Platform platform;
    private final SessionManager sessions;
    private final RequestTracker requests;
    private final PacketDispatcher dispatcher;
    private final HandshakeHandler handshake;

    private NoRiskServerApiImpl(Platform platform) {
        this.platform = platform;
        this.sessions = new SessionManager();
        this.requests = new RequestTracker(NoRiskServerApi.REQUEST_TIMEOUT_SECONDS);
        this.dispatcher = new PacketDispatcher(platform);
        this.handshake = new HandshakeHandler(platform, sessions, dispatcher);
    }

    public static NoRiskServerApiImpl create(Platform platform) {
        NoRiskServerApiImpl api = new NoRiskServerApiImpl(platform);
        instance = api;
        return api;
    }

    public static NoRiskServerApiImpl get() {
        NoRiskServerApiImpl api = instance;
        if (api == null) {
            throw new IllegalStateException("NoRiskServerApi not initialized, is the nrc-server-api platform plugin installed?");
        }
        return api;
    }

    @Override
    public Optional<NrcPlayer> player(UUID uuid) {
        return sessions.player(uuid);
    }

    @Override
    public boolean isNrcPlayer(UUID uuid) {
        return sessions.contains(uuid);
    }

    @Override
    public Collection<NrcPlayer> players() {
        return sessions.players();
    }

    @Override
    public <T extends Packet> void on(Class<T> packetClass, BiConsumer<NrcPlayer, T> handler) {
        dispatcher.on(packetClass, handler);
    }

    @Override
    public void onJoin(Consumer<NrcPlayer> handler) {
        sessions.addJoinHandler(handler);
    }

    @Override
    public void onQuit(Consumer<NrcPlayer> handler) {
        sessions.addQuitHandler(handler);
    }

    @Override
    public void handleChannelRegistered(UUID uuid) {
        handshake.channelRegistered(uuid);
    }

    @Override
    public void handleMessage(UUID uuid, byte[] data) {
        try {
            PacketCodec.Envelope envelope = decode(uuid, data);
            if (envelope.data() instanceof HandshakeResponsePacket response) {
                handshake.handle(uuid, response, this);
                return;
            }
            Optional<NrcPlayer> optionalPlayer = sessions.player(uuid);
            if (optionalPlayer.isEmpty()) {
                return;
            }
            if (envelope.id() != null && requests.complete(envelope.id(), envelope.data())) {
                return;
            }
            dispatcher.dispatch(optionalPlayer.get(), envelope.data());
        } catch (IOException | RuntimeException exception) {
            platform.warn("Dropped malformed packet from " + uuid + ": " + exception.getMessage());
        }
    }

    private PacketCodec.Envelope decode(UUID uuid, byte[] data) throws IOException {
        ProtocolVersion version = sessions.player(uuid).map(NrcPlayer::protocolVersion)
                .map(ProtocolVersion::of).orElse(ProtocolVersion.V1);
        return PacketCodec.decode(data, version);
    }

    @Override
    public void handleQuit(UUID uuid) {
        sessions.quit(uuid, (handler, player) -> dispatcher.invoke(() -> handler.accept(player)));
    }

    public void send(UUID uuid, String requestId, Packet packet, ProtocolVersion version) {
        platform.send(uuid, PacketCodec.encode(requestId, packet, version));
    }

    public <R extends Packet> CompletableFuture<R> request(UUID uuid, Packet packet, Class<R> responseClass, ProtocolVersion version) {
        CompletableFuture<Packet> future = new CompletableFuture<>();
        String requestId = requests.register(future);
        CompletableFuture<R> result = future.thenApply(response -> {
            if (!responseClass.isInstance(response)) {
                throw new IllegalStateException("Expected " + responseClass.getSimpleName() + " but got " + response.getClass().getSimpleName());
            }
            return responseClass.cast(response);
        });
        send(uuid, requestId, packet, version);
        return result;
    }
}
