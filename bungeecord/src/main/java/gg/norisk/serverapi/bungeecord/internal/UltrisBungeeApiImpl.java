package gg.norisk.serverapi.bungeecord.internal;

import gg.norisk.serverapi.UltrisApi;
import gg.norisk.serverapi.bungeecord.UltrisBungeeApi;
import gg.norisk.serverapi.bungeecord.NrcBungeePlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class UltrisBungeeApiImpl implements UltrisBungeeApi {

    private static volatile UltrisBungeeApiImpl instance;

    private final UltrisApi coreApi;

    public UltrisBungeeApiImpl(@NonNull UltrisApi coreApi) {
        this.coreApi = coreApi;
    }

    public static UltrisBungeeApiImpl create(UltrisApi coreApi) {
        UltrisBungeeApiImpl api = new UltrisBungeeApiImpl(coreApi);
        instance = api;
        return api;
    }

    public static UltrisBungeeApiImpl get() {
        UltrisBungeeApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("UltrisBungeeApi not initialized, is the Ultris BungeeCord plugin enabled?");
        }
        return current;
    }

    @Override
    public CompletableFuture<Optional<NrcBungeePlayer>> getNrc(ProxiedPlayer player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUniqueId());
    }

    @Override
    public CompletableFuture<Optional<NrcBungeePlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrcPlayer(uuid).thenApply(opt -> opt.map(NrcBungeePlayer::new));
    }

    @Override
    public CompletableFuture<Boolean> isNrc(ProxiedPlayer player) {
        return player == null ? CompletableFuture.completedFuture(false) : isNrc(player.getUniqueId());
    }

    @Override
    public CompletableFuture<Boolean> isNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(false) : coreApi.isNrcPlayer(uuid);
    }

    @Override
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcBungeePlayer, T> handler) {
        coreApi.onPacket(type, (player, packet) -> handler.accept(new NrcBungeePlayer(player), packet));
    }
}
