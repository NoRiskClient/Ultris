package gg.norisk.serverapi.bukkit.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.bukkit.NoRiskBukkitApi;
import gg.norisk.serverapi.bukkit.NrcBukkitPlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class NoRiskBukkitApiImpl implements NoRiskBukkitApi {

    private static volatile NoRiskBukkitApiImpl instance;

    private final NoRiskServerApi coreApi;

    public NoRiskBukkitApiImpl(@NonNull NoRiskServerApi coreApi) {
        this.coreApi = coreApi;
    }

    public static NoRiskBukkitApiImpl create(NoRiskServerApi coreApi) {
        NoRiskBukkitApiImpl api = new NoRiskBukkitApiImpl(coreApi);
        instance = api;
        return api;
    }

    public static NoRiskBukkitApiImpl get() {
        NoRiskBukkitApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("NoRiskBukkitApi not initialized, is the NoRiskClientServerAPI plugin enabled?");
        }
        return current;
    }

    @Override
    public Optional<NrcBukkitPlayer> player(Player player) {
        return player == null ? Optional.empty() : player(player.getUniqueId());
    }

    @Override
    public Optional<NrcBukkitPlayer> player(UUID uuid) {
        return uuid == null ? Optional.empty() : coreApi.player(uuid).map(NrcBukkitPlayer::new);
    }

    @Override
    public boolean isNrcPlayer(Player player) {
        return player != null && isNrcPlayer(player.getUniqueId());
    }

    @Override
    public boolean isNrcPlayer(UUID uuid) {
        return uuid != null && coreApi.isNrcPlayer(uuid);
    }

    @Override
    public Collection<NrcBukkitPlayer> players() {
        return coreApi.players().stream().map(NrcBukkitPlayer::new).toList();
    }

    @Override
    public CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(Player player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUniqueId());
    }

    @Override
    public CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(Player player, Duration timeout) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUniqueId(), timeout);
    }

    @Override
    public CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrc(uuid).thenApply(opt -> opt.map(NrcBukkitPlayer::new));
    }

    @Override
    public CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(UUID uuid, Duration timeout) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrc(uuid, timeout).thenApply(opt -> opt.map(NrcBukkitPlayer::new));
    }

    @Override
    public CompletableFuture<Boolean> isNrc(Player player) {
        return player == null ? CompletableFuture.completedFuture(false) : isNrc(player.getUniqueId());
    }

    @Override
    public CompletableFuture<Boolean> isNrc(Player player, Duration timeout) {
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
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcBukkitPlayer, T> handler) {
        coreApi.on(type, (player, packet) -> handler.accept(new NrcBukkitPlayer(player), packet));
    }
}
