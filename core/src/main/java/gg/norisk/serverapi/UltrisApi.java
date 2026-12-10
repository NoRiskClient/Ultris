package gg.norisk.serverapi;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.protocol.ProtocolVersion;
import gg.norisk.serverapi.internal.UltrisApiImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface UltrisApi {

    String CHANNEL = "ultris:nrc";
    int PROTOCOL_VERSION = ProtocolVersion.V1.number();
    List<Integer> SUPPORTED_PROTOCOL_VERSIONS = ProtocolVersion.supportedNumbers();
    String API_VERSION = PROTOCOL_VERSION + ".0.0";
    long REQUEST_TIMEOUT_SECONDS = 30;

    static UltrisApi create(Platform platform) {
        return UltrisApiImpl.create(platform);
    }

    static UltrisApi get() {
        return UltrisApiImpl.get();
    }

    CompletableFuture<Optional<NrcPlayer>> getNrcPlayer(UUID uuid);

    CompletableFuture<Boolean> isNrcPlayer(UUID uuid);

    <T extends Packet> void onPacket(Class<T> packetClass, BiConsumer<NrcPlayer, T> handler);

    void handleChannelRegistered(UUID uuid);

    void handleMessage(UUID uuid, byte[] data);

    void handleQuit(UUID uuid);
}
