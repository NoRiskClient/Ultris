package gg.norisk.ultris;

import gg.norisk.ultris.internal.UltrisApiImpl;
import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.c2s.HandshakeResponsePacket;
import gg.norisk.ultris.packet.c2s.InstalledModsResponsePacket;
import gg.norisk.ultris.packet.model.InstalledMod;
import gg.norisk.ultris.packet.protocol.ProtocolVersion;
import gg.norisk.ultris.packet.s2c.InstalledModsPacket;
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

    public boolean hasNrcPlus() {
        return handshake.nrcPlus();
    }

    public CompletableFuture<List<InstalledMod>> mods() {
        return request(new InstalledModsPacket(), InstalledModsResponsePacket.class).thenApply(InstalledModsResponsePacket::mods);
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
