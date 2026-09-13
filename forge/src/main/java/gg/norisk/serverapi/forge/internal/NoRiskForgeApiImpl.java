package gg.norisk.serverapi.forge.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.forge.NoRiskForgeApi;
import gg.norisk.serverapi.forge.NrcForgePlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.minecraft.server.level.ServerPlayer;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class NoRiskForgeApiImpl implements NoRiskForgeApi {

    private static volatile NoRiskForgeApiImpl instance;

    private final NoRiskServerApi coreApi;

    public NoRiskForgeApiImpl(@NonNull NoRiskServerApi coreApi) {
        this.coreApi = coreApi;
    }

    public static NoRiskForgeApiImpl create(NoRiskServerApi coreApi) {
        NoRiskForgeApiImpl api = new NoRiskForgeApiImpl(coreApi);
        instance = api;
        return api;
    }

    public static NoRiskForgeApiImpl get() {
        NoRiskForgeApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("NoRiskForgeApi not initialized, is the nrc_server_api mod loaded?");
        }
        return current;
    }

    @Override
    public Optional<NrcForgePlayer> player(ServerPlayer player) {
        return player == null ? Optional.empty() : player(player.getUUID());
    }

    @Override
    public Optional<NrcForgePlayer> player(UUID uuid) {
        return uuid == null ? Optional.empty() : coreApi.player(uuid).map(NrcForgePlayer::new);
    }

    @Override
    public boolean isNrcPlayer(ServerPlayer player) {
        return player != null && isNrcPlayer(player.getUUID());
    }

    @Override
    public boolean isNrcPlayer(UUID uuid) {
        return uuid != null && coreApi.isNrcPlayer(uuid);
    }

    @Override
    public Collection<NrcForgePlayer> players() {
        return coreApi.players().stream().map(NrcForgePlayer::new).toList();
    }

    @Override
    public CompletableFuture<Optional<NrcForgePlayer>> getNrc(ServerPlayer player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUUID());
    }

    @Override
    public CompletableFuture<Optional<NrcForgePlayer>> getNrc(ServerPlayer player, Duration timeout) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUUID(), timeout);
    }

    @Override
    public CompletableFuture<Optional<NrcForgePlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrc(uuid).thenApply(opt -> opt.map(NrcForgePlayer::new));
    }

    @Override
    public CompletableFuture<Optional<NrcForgePlayer>> getNrc(UUID uuid, Duration timeout) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrc(uuid, timeout).thenApply(opt -> opt.map(NrcForgePlayer::new));
    }

    @Override
    public CompletableFuture<Boolean> isNrc(ServerPlayer player) {
        return player == null ? CompletableFuture.completedFuture(false) : isNrc(player.getUUID());
    }

    @Override
    public CompletableFuture<Boolean> isNrc(ServerPlayer player, Duration timeout) {
        return player == null ? CompletableFuture.completedFuture(false) : isNrc(player.getUUID(), timeout);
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
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcForgePlayer, T> handler) {
        coreApi.on(type, (player, packet) -> handler.accept(new NrcForgePlayer(player), packet));
    }
}
