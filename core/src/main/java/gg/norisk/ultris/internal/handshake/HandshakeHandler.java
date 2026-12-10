package gg.norisk.ultris.internal.handshake;

import gg.norisk.ultris.UltrisApi;
import gg.norisk.ultris.NrcPlayer;
import gg.norisk.ultris.Platform;
import gg.norisk.ultris.internal.UltrisApiImpl;
import gg.norisk.ultris.internal.session.SessionManager;
import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.PacketCodec;
import gg.norisk.ultris.packet.c2s.HandshakeResponsePacket;
import gg.norisk.ultris.packet.protocol.ProtocolVersion;
import gg.norisk.ultris.packet.s2c.HandshakePacket;
import lombok.extern.java.Log;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

@Log
public final class HandshakeHandler {
    private static final long TIMEOUT_SECONDS = 10;

    private final Platform platform;
    private final SessionManager sessions;
    private final Map<UUID, List<CompletableFuture<Optional<NrcPlayer>>>> pending = new ConcurrentHashMap<>();

    public HandshakeHandler(Platform platform, SessionManager sessions) {
        this.platform = platform;
        this.sessions = sessions;
    }

    public CompletableFuture<Optional<NrcPlayer>> track(UUID uuid) {
        CompletableFuture<Optional<NrcPlayer>> future = new CompletableFuture<>();
        pending.computeIfAbsent(uuid, k -> new CopyOnWriteArrayList<>()).add(future);
        future.completeOnTimeout(Optional.empty(), TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .whenComplete((result, throwable) -> remove(uuid, future));
        return future;
    }

    public void channelRegistered(UUID uuid) {
        send(uuid, new HandshakePacket(UltrisApi.PROTOCOL_VERSION, UltrisApi.SUPPORTED_PROTOCOL_VERSIONS, UltrisApi.API_VERSION));
    }

    public void handle(UUID uuid, HandshakeResponsePacket handshake, UltrisApiImpl api) {
        if (!UltrisApi.SUPPORTED_PROTOCOL_VERSIONS.contains(handshake.protocolVersion())) {
            log.warning("Rejected " + uuid + " (client " + handshake.clientVersion() + "): unsupported protocol " + handshake.protocolVersion());
            abort(uuid);
            return;
        }

        NrcPlayer player = new NrcPlayer(uuid, handshake, handshake.protocolVersion(), api);
        sessions.add(player);
        complete(uuid, player);
    }

    public void abort(UUID uuid) {
        List<CompletableFuture<Optional<NrcPlayer>>> futures = pending.remove(uuid);
        if (futures != null) {
            for (CompletableFuture<Optional<NrcPlayer>> future : futures) {
                future.complete(Optional.empty());
            }
        }
    }

    private void complete(UUID uuid, NrcPlayer player) {
        List<CompletableFuture<Optional<NrcPlayer>>> futures = pending.remove(uuid);
        if (futures != null) {
            for (CompletableFuture<Optional<NrcPlayer>> future : futures) {
                future.complete(Optional.of(player));
            }
        }
    }

    private void remove(UUID uuid, CompletableFuture<Optional<NrcPlayer>> future) {
        pending.computeIfPresent(uuid, (key, list) -> {
            list.remove(future);
            return list.isEmpty() ? null : list;
        });
    }

    private void send(UUID uuid, Packet packet) {
        platform.send(uuid, PacketCodec.encode(null, packet, ProtocolVersion.of(UltrisApi.PROTOCOL_VERSION)));
    }
}
