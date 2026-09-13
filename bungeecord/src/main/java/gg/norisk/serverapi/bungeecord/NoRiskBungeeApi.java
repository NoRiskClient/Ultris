package gg.norisk.serverapi.bungeecord;

import gg.norisk.serverapi.bungeecord.internal.NoRiskBungeeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskBungeeApi {

    static NoRiskBungeeApi get() {
        return NoRiskBungeeApiImpl.get();
    }

    Optional<NrcBungeePlayer> player(ProxiedPlayer player);

    Optional<NrcBungeePlayer> player(UUID uuid);

    boolean isNrcPlayer(ProxiedPlayer player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcBungeePlayer> players();

    CompletableFuture<Optional<NrcBungeePlayer>> getNrc(ProxiedPlayer player);

    CompletableFuture<Optional<NrcBungeePlayer>> getNrc(ProxiedPlayer player, Duration timeout);

    CompletableFuture<Optional<NrcBungeePlayer>> getNrc(UUID uuid);

    CompletableFuture<Optional<NrcBungeePlayer>> getNrc(UUID uuid, Duration timeout);

    CompletableFuture<Boolean> isNrc(ProxiedPlayer player);

    CompletableFuture<Boolean> isNrc(ProxiedPlayer player, Duration timeout);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(UUID uuid, Duration timeout);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcBungeePlayer, T> handler);
}
