package gg.norisk.serverapi.fabric;

import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import lombok.Getter;
import lombok.experimental.Accessors;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Getter
@Accessors(fluent = true)
public final class NrcFabricPlayer {

    private final NrcPlayer handle;
    private final Supplier<MinecraftServer> server;

    public NrcFabricPlayer(NrcPlayer handle, Supplier<MinecraftServer> server) {
        this.handle = Objects.requireNonNull(handle, "handle");
        this.server = Objects.requireNonNull(server, "server");
    }

    public ServerPlayer player() {
        MinecraftServer current = server.get();
        return current == null ? null : current.getPlayerList().getPlayer(handle.uuid());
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NrcFabricPlayer that = (NrcFabricPlayer) o;
        return Objects.equals(handle.uuid(), that.handle.uuid());
    }

    @Override
    public int hashCode() {
        return Objects.hash(handle.uuid());
    }

    @Override
    public String toString() {
        return "NrcFabricPlayer[" + handle.uuid() + "]";
    }
}
