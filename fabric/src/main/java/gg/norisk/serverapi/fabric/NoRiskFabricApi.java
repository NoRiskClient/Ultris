package gg.norisk.serverapi.fabric;

import gg.norisk.serverapi.fabric.internal.NoRiskFabricApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskFabricApi {

    static NoRiskFabricApi get() {
        return NoRiskFabricApiImpl.get();
    }

    Optional<NrcFabricPlayer> player(ServerPlayer player);

    Optional<NrcFabricPlayer> player(UUID uuid);

    boolean isNrcPlayer(ServerPlayer player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcFabricPlayer> players();

    CompletableFuture<Optional<NrcFabricPlayer>> getNrc(ServerPlayer player);

    CompletableFuture<Optional<NrcFabricPlayer>> getNrc(ServerPlayer player, Duration timeout);

    CompletableFuture<Optional<NrcFabricPlayer>> getNrc(UUID uuid);

    CompletableFuture<Optional<NrcFabricPlayer>> getNrc(UUID uuid, Duration timeout);

    CompletableFuture<Boolean> isNrc(ServerPlayer player);

    CompletableFuture<Boolean> isNrc(ServerPlayer player, Duration timeout);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(UUID uuid, Duration timeout);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcFabricPlayer, T> handler);
}
