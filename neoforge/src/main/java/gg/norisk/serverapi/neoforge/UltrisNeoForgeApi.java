package gg.norisk.serverapi.neoforge;

import gg.norisk.serverapi.neoforge.internal.UltrisNeoForgeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface UltrisNeoForgeApi {

    static UltrisNeoForgeApi get() {
        return UltrisNeoForgeApiImpl.get();
    }

    CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(ServerPlayer player);

    CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(ServerPlayer player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcNeoForgePlayer, T> handler);
}
