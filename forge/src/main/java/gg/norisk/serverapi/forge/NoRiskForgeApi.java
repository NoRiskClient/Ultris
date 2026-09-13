package gg.norisk.serverapi.forge;

import gg.norisk.serverapi.forge.internal.NoRiskForgeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskForgeApi {

    static NoRiskForgeApi get() {
        return NoRiskForgeApiImpl.get();
    }

    Optional<NrcForgePlayer> player(ServerPlayer player);

    Optional<NrcForgePlayer> player(UUID uuid);

    boolean isNrcPlayer(ServerPlayer player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcForgePlayer> players();

    CompletableFuture<Optional<NrcForgePlayer>> getNrc(ServerPlayer player);

    CompletableFuture<Optional<NrcForgePlayer>> getNrc(ServerPlayer player, Duration timeout);

    CompletableFuture<Optional<NrcForgePlayer>> getNrc(UUID uuid);

    CompletableFuture<Optional<NrcForgePlayer>> getNrc(UUID uuid, Duration timeout);

    CompletableFuture<Boolean> isNrc(ServerPlayer player);

    CompletableFuture<Boolean> isNrc(ServerPlayer player, Duration timeout);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(UUID uuid, Duration timeout);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcForgePlayer, T> handler);
}
