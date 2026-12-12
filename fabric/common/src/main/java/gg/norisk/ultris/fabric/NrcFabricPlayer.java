package gg.norisk.ultris.fabric;

import gg.norisk.ultris.NrcPlayer;
import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.c2s.HandshakeResponsePacket;
import gg.norisk.ultris.packet.model.InstalledMod;
import lombok.Getter;
import lombok.NonNull;
import lombok.experimental.Accessors;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Getter
@Accessors(fluent = true)
public final class NrcFabricPlayer {

    private final NrcPlayer handle;
    private final Supplier<MinecraftServer> server;

    public NrcFabricPlayer(@NonNull NrcPlayer handle, @NonNull Supplier<MinecraftServer> server) {
        this.handle = handle;
        this.server = server;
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
