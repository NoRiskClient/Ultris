package gg.norisk.serverapi.neoforge;

import gg.norisk.serverapi.neoforge.internal.NoRiskNeoForgeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskNeoForgeApi {

    static NoRiskNeoForgeApi get() {
        return NoRiskNeoForgeApiImpl.get();
    }

    Optional<NrcNeoForgePlayer> player(ServerPlayer player);

    Optional<NrcNeoForgePlayer> player(UUID uuid);

    boolean isNrcPlayer(ServerPlayer player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcNeoForgePlayer> players();

    CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(ServerPlayer player);

    CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(ServerPlayer player, Duration timeout);

    CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(UUID uuid);

    CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(UUID uuid, Duration timeout);

    CompletableFuture<Boolean> isNrc(ServerPlayer player);

    CompletableFuture<Boolean> isNrc(ServerPlayer player, Duration timeout);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(UUID uuid, Duration timeout);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcNeoForgePlayer, T> handler);
}
