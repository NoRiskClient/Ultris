package gg.norisk.serverapi.fabric.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.fabric.NoRiskFabricApi;
import gg.norisk.serverapi.fabric.NrcFabricPlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class NoRiskFabricApiImpl implements NoRiskFabricApi {

    private static volatile NoRiskFabricApiImpl instance;

    private final NoRiskServerApi coreApi;
    private final Supplier<MinecraftServer> server;

    public NoRiskFabricApiImpl(@NonNull NoRiskServerApi coreApi, @NonNull Supplier<MinecraftServer> server) {
        this.coreApi = coreApi;
        this.server = server;
    }

    public static NoRiskFabricApiImpl create(NoRiskServerApi coreApi, Supplier<MinecraftServer> server) {
        NoRiskFabricApiImpl api = new NoRiskFabricApiImpl(coreApi, server);
        instance = api;
        return api;
    }

    public static NoRiskFabricApiImpl get() {
        NoRiskFabricApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("NoRiskFabricApi not initialized, is the nrc-server-api Fabric mod loaded?");
        }
        return current;
    }

    private NrcFabricPlayer wrap(NrcPlayer player) {
        return new NrcFabricPlayer(player, server);
    }

    @Override
    public Optional<NrcFabricPlayer> player(ServerPlayer player) {
        return player == null ? Optional.empty() : player(player.getUUID());
    }

    @Override
    public Optional<NrcFabricPlayer> player(UUID uuid) {
        return uuid == null ? Optional.empty() : coreApi.player(uuid).map(this::wrap);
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
    public Collection<NrcFabricPlayer> players() {
        return coreApi.players().stream().map(this::wrap).toList();
    }

    @Override
    public CompletableFuture<Optional<NrcFabricPlayer>> getNrc(ServerPlayer player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUUID());
    }

    @Override
    public CompletableFuture<Optional<NrcFabricPlayer>> getNrc(ServerPlayer player, Duration timeout) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUUID(), timeout);
    }

    @Override
    public CompletableFuture<Optional<NrcFabricPlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrc(uuid).thenApply(opt -> opt.map(this::wrap));
    }

    @Override
    public CompletableFuture<Optional<NrcFabricPlayer>> getNrc(UUID uuid, Duration timeout) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrc(uuid, timeout).thenApply(opt -> opt.map(this::wrap));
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
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcFabricPlayer, T> handler) {
        coreApi.on(type, (player, packet) -> handler.accept(wrap(player), packet));
    }
}
