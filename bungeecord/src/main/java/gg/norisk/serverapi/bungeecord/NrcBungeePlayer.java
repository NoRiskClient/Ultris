package gg.norisk.serverapi.bungeecord;

import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class NrcBungeePlayer {

    private final NrcPlayer handle;

    public NrcBungeePlayer(NrcPlayer handle) {
        this.handle = handle;
    }

    public ProxiedPlayer player() {
        return ProxyServer.getInstance().getPlayer(handle.uuid());
    }

    public ProxiedPlayer proxiedPlayer() {
        return player();
    }

    public UUID uuid() {
        return handle.uuid();
    }

    public HandshakeResponsePacket handshake() {
        return handle.handshake();
    }

    public int protocolVersion() {
        return handle.protocolVersion();
    }

    public void send(Packet packet) {
        handle.send(packet);
    }

    public <R extends Packet> CompletableFuture<R> request(Packet packet, Class<R> responseClass) {
        return handle.request(packet, responseClass);
    }

    public NrcPlayer handle() {
        return handle;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NrcBungeePlayer that = (NrcBungeePlayer) o;
        return handle.uuid().equals(that.handle.uuid());
    }

    @Override
    public int hashCode() {
        return handle.uuid().hashCode();
    }

    @Override
    public String toString() {
        return "NrcBungeePlayer[" + handle.uuid() + "]";
    }
}
