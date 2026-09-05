package gg.norisk.serverapi;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.internal.NoRiskServerApiImpl;
import lombok.Getter;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Getter
public final class NrcPlayer {

    private final UUID uuid;
    private final HandshakeResponsePacket handshake;
    private final int protocolVersion;
    private final NoRiskServerApiImpl api;

    public NrcPlayer(UUID uuid, HandshakeResponsePacket handshake, int protocolVersion, NoRiskServerApiImpl api) {
        this.uuid = uuid;
        this.handshake = handshake;
        this.protocolVersion = protocolVersion;
        this.api = api;
    }

    public UUID uuid() {
        return uuid;
    }

    public HandshakeResponsePacket handshake() {
        return handshake;
    }

    public int protocolVersion() {
        return protocolVersion;
    }

    public void send(Packet packet) {
        api.send(uuid, null, packet, gg.norisk.serverapi.packet.protocol.ProtocolVersion.of(protocolVersion));
    }

    public <R extends Packet> CompletableFuture<R> request(Packet packet, Class<R> responseClass) {
        return api.request(uuid, packet, responseClass, gg.norisk.serverapi.packet.protocol.ProtocolVersion.of(protocolVersion));
    }

    @Override
    public String toString() {
        return "NrcPlayer[" + uuid + ", " + handshake + "]";
    }
}
