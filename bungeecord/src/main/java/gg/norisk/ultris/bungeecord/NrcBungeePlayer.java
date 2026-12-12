package gg.norisk.ultris.bungeecord;

import gg.norisk.ultris.NrcPlayer;
import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.c2s.HandshakeResponsePacket;
import gg.norisk.ultris.packet.model.InstalledMod;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.Accessors;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Getter
@Accessors(fluent = true)
public final class NrcBungeePlayer {

    private final NrcPlayer handle;

    public NrcBungeePlayer(@NonNull NrcPlayer handle) {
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

    public boolean hasNrcPlus() {
        return handle.hasNrcPlus();
    }

    public CompletableFuture<List<InstalledMod>> mods() {
        return handle.mods();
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NrcBungeePlayer that = (NrcBungeePlayer) o;
        return Objects.equals(handle.uuid(), that.handle.uuid());
    }

    @Override
    public int hashCode() {
        return Objects.hash(handle.uuid());
    }

    @Override
    public String toString() {
        return "NrcBungeePlayer[" + handle.uuid() + "]";
    }
}
