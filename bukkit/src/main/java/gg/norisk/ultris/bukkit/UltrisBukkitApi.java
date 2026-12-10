package gg.norisk.ultris.bukkit;

import gg.norisk.ultris.bukkit.internal.UltrisBukkitApiImpl;
import gg.norisk.ultris.packet.Packet;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface UltrisBukkitApi {

    static UltrisBukkitApi get() {
        return UltrisBukkitApiImpl.get();
    }

    CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(Player player);

    CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(Player player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcBukkitPlayer, T> handler);
}
