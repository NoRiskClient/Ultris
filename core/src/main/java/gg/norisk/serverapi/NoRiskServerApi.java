package gg.norisk.serverapi;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.protocol.ProtocolVersion;
import gg.norisk.serverapi.internal.NoRiskServerApiImpl;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface NoRiskServerApi {

    String CHANNEL = "nrc:server_api";
    int PROTOCOL_VERSION = ProtocolVersion.V1.number();
    List<Integer> SUPPORTED_PROTOCOL_VERSIONS = ProtocolVersion.supportedNumbers();
    String API_VERSION = PROTOCOL_VERSION + ".0.0";
    long REQUEST_TIMEOUT_SECONDS = 30;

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

    <T extends Packet> void on(Class<T> packetClass, BiConsumer<NrcPlayer, T> handler);

    void onJoin(Consumer<NrcPlayer> handler);

    void onQuit(Consumer<NrcPlayer> handler);

    void handleChannelRegistered(UUID uuid);

    void handleMessage(UUID uuid, byte[] data);

    void handleQuit(UUID uuid);
}
