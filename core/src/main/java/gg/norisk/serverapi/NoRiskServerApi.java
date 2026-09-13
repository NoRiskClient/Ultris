package gg.norisk.serverapi;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.protocol.ProtocolVersion;
import gg.norisk.serverapi.internal.NoRiskServerApiImpl;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskServerApi {

    String CHANNEL = "nrc:server_api";
    int PROTOCOL_VERSION = ProtocolVersion.V1.number();
    List<Integer> SUPPORTED_PROTOCOL_VERSIONS = ProtocolVersion.supportedNumbers();
    String API_VERSION = PROTOCOL_VERSION + ".0.0";
    long REQUEST_TIMEOUT_SECONDS = 30;
    long HANDSHAKE_TIMEOUT_SECONDS = 10;
    Duration DEFAULT_HANDSHAKE_TIMEOUT = Duration.ofSeconds(HANDSHAKE_TIMEOUT_SECONDS);

    static NoRiskServerApi create(Platform platform) {
        return NoRiskServerApiImpl.create(platform);
    }

    static NoRiskServerApi init(Platform platform) {
        return create(platform);
    }

    static NoRiskServerApi get() {
        return NoRiskServerApiImpl.get();
    }

    Optional<NrcPlayer> player(UUID uuid);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcPlayer> players();

    CompletableFuture<Optional<NrcPlayer>> getNrc(UUID uuid);

    CompletableFuture<Optional<NrcPlayer>> getNrc(UUID uuid, Duration timeout);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(UUID uuid, Duration timeout);

    <T extends Packet> void on(Class<T> packetClass, BiConsumer<NrcPlayer, T> handler);

    void handleChannelRegistered(UUID uuid);

    void handleMessage(UUID uuid, byte[] data);

    void handleQuit(UUID uuid);
}
