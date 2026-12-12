package gg.norisk.ultris.bukkit;

import gg.norisk.ultris.NrcPlayer;
import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.c2s.HandshakeResponsePacket;
import gg.norisk.ultris.packet.model.InstalledMod;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.Accessors;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Getter
@Accessors(fluent = true)
public final class NrcBukkitPlayer {

    private final NrcPlayer handle;

    public NrcBukkitPlayer(@NonNull NrcPlayer handle) {
        this.handle = handle;
    }

    public Player player() {
        return Bukkit.getPlayer(handle.uuid());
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
        NrcBukkitPlayer that = (NrcBukkitPlayer) o;
        return Objects.equals(handle.uuid(), that.handle.uuid());
    }

    @Override
    public int hashCode() {
        return Objects.hash(handle.uuid());
    }

    @Override
    public String toString() {
        return "NrcBukkitPlayer[" + handle.uuid() + "]";
    }
}
