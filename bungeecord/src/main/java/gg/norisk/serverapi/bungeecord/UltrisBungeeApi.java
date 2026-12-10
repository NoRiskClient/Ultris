package gg.norisk.serverapi.bungeecord;

import gg.norisk.serverapi.bungeecord.internal.UltrisBungeeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface UltrisBungeeApi {

    static UltrisBungeeApi get() {
        return UltrisBungeeApiImpl.get();
    }

    CompletableFuture<Optional<NrcBungeePlayer>> getNrc(ProxiedPlayer player);

    CompletableFuture<Optional<NrcBungeePlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(ProxiedPlayer player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcBungeePlayer, T> handler);
}
