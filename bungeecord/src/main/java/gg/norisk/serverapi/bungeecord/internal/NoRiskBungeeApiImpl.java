package gg.norisk.serverapi.bungeecord.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.bungeecord.NoRiskBungeeApi;
import gg.norisk.serverapi.bungeecord.NrcBungeePlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class NoRiskBungeeApiImpl implements NoRiskBungeeApi {

    private static volatile NoRiskBungeeApiImpl instance;

    private final NoRiskServerApi coreApi;

    public NoRiskBungeeApiImpl(@NonNull NoRiskServerApi coreApi) {
        this.coreApi = coreApi;
    }

    public static NoRiskBungeeApiImpl create(NoRiskServerApi coreApi) {
        NoRiskBungeeApiImpl api = new NoRiskBungeeApiImpl(coreApi);
        instance = api;
        return api;
    }

    public static NoRiskBungeeApiImpl get() {
        NoRiskBungeeApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("NoRiskBungeeApi not initialized, is the nrc-server-api BungeeCord plugin enabled?");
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
