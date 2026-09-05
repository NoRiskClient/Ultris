package gg.norisk.serverapi;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class NrcPlayer {

    private final UUID uuid;
    private final HandshakeResponsePacket handshake;
    private final NoRiskServerApi api;

    NrcPlayer(UUID uuid, HandshakeResponsePacket handshake, NoRiskServerApi api) {
        this.uuid = uuid;
        this.handshake = handshake;
        this.api = api;
    }

    public UUID uuid() {
        return uuid;
    }

    public HandshakeResponsePacket handshake() {
        return handshake;
    }

    public void send(Packet packet) {
        api.send(uuid, null, packet);
    }

    public <R extends Packet> CompletableFuture<R> request(Packet packet, Class<R> responseClass) {
        return api.request(uuid, packet, responseClass);
    }

    @Override
    public String toString() {
        return "NrcPlayer[" + uuid + ", " + handshake + "]";
    }
}
