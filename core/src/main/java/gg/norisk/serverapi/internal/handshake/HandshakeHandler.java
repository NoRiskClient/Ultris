package gg.norisk.serverapi.internal.handshake;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.Platform;
import gg.norisk.serverapi.internal.NoRiskServerApiImpl;
import gg.norisk.serverapi.internal.session.SessionManager;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.PacketCodec;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.packet.protocol.ProtocolVersion;
import gg.norisk.serverapi.packet.s2c.HandshakePacket;
import lombok.extern.log4j.Log4j2;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;

@Log4j2
public final class HandshakeHandler {
    private final Platform platform;
    private final SessionManager sessions;
    private final Map<UUID, List<CompletableFuture<Optional<NrcPlayer>>>> pending = new ConcurrentHashMap<>();

    public HandshakeHandler(Platform platform, SessionManager sessions) {
        this.platform = platform;
        this.sessions = sessions;
    }

    public CompletableFuture<Optional<NrcPlayer>> track(UUID uuid, Duration timeout) {
        CompletableFuture<Optional<NrcPlayer>> future = new CompletableFuture<>();
        pending.computeIfAbsent(uuid, k -> new CopyOnWriteArrayList<>()).add(future);
        future.completeOnTimeout(Optional.empty(), timeout.toMillis(), TimeUnit.MILLISECONDS)
                .whenComplete((result, throwable) -> remove(uuid, future));
        return future;
    }

    public void channelRegistered(UUID uuid) {
        send(uuid, new HandshakePacket(NoRiskServerApi.PROTOCOL_VERSION, NoRiskServerApi.SUPPORTED_PROTOCOL_VERSIONS, NoRiskServerApi.API_VERSION));
    }

    public void handle(UUID uuid, HandshakeResponsePacket handshake, NoRiskServerApiImpl api) {
        if (!NoRiskServerApi.SUPPORTED_PROTOCOL_VERSIONS.contains(handshake.protocolVersion())) {
            log.warn("Rejected " + uuid + " (client " + handshake.clientVersion() + "): unsupported protocol " + handshake.protocolVersion());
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
        platform.send(uuid, PacketCodec.encode(null, packet, ProtocolVersion.of(NoRiskServerApi.PROTOCOL_VERSION)));
    }
}
