package gg.norisk.serverapi;

import gg.norisk.serverapi.internal.UltrisApiImpl;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.packet.model.InstalledMod;
import gg.norisk.serverapi.packet.protocol.ProtocolVersion;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Getter
@Accessors(fluent = true)
public final class NrcPlayer {

    private final UUID uuid;
    private final HandshakeResponsePacket handshake;
    private final int protocolVersion;
    private final UltrisApiImpl api;

    public NrcPlayer(UUID uuid, HandshakeResponsePacket handshake, int protocolVersion, UltrisApiImpl api) {
        this.uuid = uuid;
        this.handshake = handshake;
        this.protocolVersion = protocolVersion;
        this.api = api;
    }

    public List<InstalledMod> mods() {
        return api.mods(uuid);
    }

    public void send(Packet packet) {
        api.send(uuid, null, packet, ProtocolVersion.of(protocolVersion));
    }

    public <R extends Packet> CompletableFuture<R> request(Packet packet, Class<R> responseClass) {
        return api.request(uuid, packet, responseClass, ProtocolVersion.of(protocolVersion));
    }

    @Override
    public String toString() {
        return "NrcPlayer[" + uuid + ", " + handshake + "]";
    }
}
