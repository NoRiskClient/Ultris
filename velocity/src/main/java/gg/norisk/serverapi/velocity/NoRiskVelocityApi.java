package gg.norisk.serverapi.velocity;

import com.velocitypowered.api.proxy.Player;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.velocity.internal.NoRiskVelocityApiImpl;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskVelocityApi {

    static NoRiskVelocityApi get() {
        return NoRiskVelocityApiImpl.get();
    }

    Optional<NrcVelocityPlayer> player(Player player);

    Optional<NrcVelocityPlayer> player(UUID uuid);

    boolean isNrcPlayer(Player player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcVelocityPlayer> players();

    CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(Player player);

    CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(Player player, Duration timeout);

    CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(UUID uuid);

    CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(UUID uuid, Duration timeout);

    CompletableFuture<Boolean> isNrc(Player player);

    CompletableFuture<Boolean> isNrc(Player player, Duration timeout);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(UUID uuid, Duration timeout);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcVelocityPlayer, T> handler);
}
