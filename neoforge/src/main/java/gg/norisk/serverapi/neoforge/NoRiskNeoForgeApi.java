package gg.norisk.serverapi.neoforge;

import gg.norisk.serverapi.neoforge.internal.NoRiskNeoForgeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskNeoForgeApi {

    static NoRiskNeoForgeApi get() {
        return NoRiskNeoForgeApiImpl.get();
    }

    CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(ServerPlayer player);

    CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(ServerPlayer player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcNeoForgePlayer, T> handler);
}
