package gg.norisk.serverapi.bungeecord.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.bungeecord.NoRiskBungeeApi;
import gg.norisk.serverapi.bungeecord.NrcBungeePlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.time.Duration;
import java.util.Collection;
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
    public Optional<NrcBungeePlayer> player(ProxiedPlayer player) {
        if (player == null) {
            return Optional.empty();
        }
        return player(player.getUniqueId());
    }

    @Override
    public Optional<NrcBungeePlayer> player(UUID uuid) {
        if (uuid == null) {
            return Optional.empty();
        }
        return coreApi.player(uuid).map(NrcBungeePlayer::new);
    }

    @Override
    public boolean isNrcPlayer(ProxiedPlayer player) {
        return player != null && isNrcPlayer(player.getUniqueId());
    }

    @Override
    public boolean isNrcPlayer(UUID uuid) {
        return uuid != null && coreApi.isNrcPlayer(uuid);
    }

    @Override
    public Collection<NrcBungeePlayer> players() {
        return coreApi.players().stream().map(NrcBungeePlayer::new).toList();
    }

    @Override
    public CompletableFuture<Optional<NrcBungeePlayer>> getNrc(ProxiedPlayer player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUniqueId());
    }

    @Override
    public CompletableFuture<Optional<NrcBungeePlayer>> getNrc(ProxiedPlayer player, Duration timeout) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUniqueId(), timeout);
    }

    @Override
    public CompletableFuture<Optional<NrcBungeePlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrc(uuid).thenApply(opt -> opt.map(NrcBungeePlayer::new));
    }

    @Override
    public CompletableFuture<Optional<NrcBungeePlayer>> getNrc(UUID uuid, Duration timeout) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrc(uuid, timeout).thenApply(opt -> opt.map(NrcBungeePlayer::new));
    }

    @Override
    public CompletableFuture<Boolean> isNrc(ProxiedPlayer player) {
        return player == null ? CompletableFuture.completedFuture(false) : isNrc(player.getUniqueId());
    }

    @Override
    public CompletableFuture<Boolean> isNrc(ProxiedPlayer player, Duration timeout) {
        return player == null ? CompletableFuture.completedFuture(false) : isNrc(player.getUniqueId(), timeout);
    }

    @Override
    public CompletableFuture<Boolean> isNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(false) : coreApi.isNrc(uuid);
    }

    @Override
    public CompletableFuture<Boolean> isNrc(UUID uuid, Duration timeout) {
        return uuid == null ? CompletableFuture.completedFuture(false) : coreApi.isNrc(uuid, timeout);
    }

    @Override
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcBungeePlayer, T> handler) {
        coreApi.on(type, (player, packet) -> handler.accept(new NrcBungeePlayer(player), packet));
    }
}
