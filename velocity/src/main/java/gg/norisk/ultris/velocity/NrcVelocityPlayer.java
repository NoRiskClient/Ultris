package gg.norisk.ultris.velocity;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import gg.norisk.ultris.NrcPlayer;
import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.c2s.HandshakeResponsePacket;
import gg.norisk.ultris.packet.model.InstalledMod;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Getter
@Accessors(fluent = true)
public final class NrcVelocityPlayer {

    private final NrcPlayer handle;
    private final ProxyServer proxy;

    public NrcVelocityPlayer(@NonNull NrcPlayer handle, @NonNull ProxyServer proxy) {
        this.handle = handle;
        this.proxy = proxy;
    }

    public Optional<Player> player() {
        return proxy.getPlayer(handle.uuid());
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
        NrcVelocityPlayer that = (NrcVelocityPlayer) o;
        return Objects.equals(handle.uuid(), that.handle.uuid());
    }

    @Override
    public int hashCode() {
        return Objects.hash(handle.uuid());
    }

    @Override
    public String toString() {
        return "NrcVelocityPlayer[" + handle.uuid() + "]";
    }
}
