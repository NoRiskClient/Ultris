package gg.norisk.serverapi.bukkit;

import gg.norisk.serverapi.bukkit.internal.NoRiskBukkitApiImpl;
import gg.norisk.serverapi.packet.Packet;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskBukkitApi {

    static NoRiskBukkitApi get() {
        return NoRiskBukkitApiImpl.get();
    }

    CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(Player player);

    CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(Player player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcBukkitPlayer, T> handler);
}
