package gg.norisk.serverapi.bukkit;

import gg.norisk.serverapi.bukkit.internal.NoRiskBukkitApiImpl;
import gg.norisk.serverapi.packet.Packet;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskBukkitApi {

    static NoRiskBukkitApi get() {
        return NoRiskBukkitApiImpl.get();
    }

    Optional<NrcBukkitPlayer> player(Player player);

    Optional<NrcBukkitPlayer> player(UUID uuid);

    boolean isNrcPlayer(Player player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcBukkitPlayer> players();

    CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(Player player);

    CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(Player player, Duration timeout);

    CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(UUID uuid);

    CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(UUID uuid, Duration timeout);

    CompletableFuture<Boolean> isNrc(Player player);

    CompletableFuture<Boolean> isNrc(Player player, Duration timeout);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(UUID uuid, Duration timeout);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcBukkitPlayer, T> handler);
}
