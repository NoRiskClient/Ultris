package gg.norisk.serverapi.fabric.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.fabric.NoRiskFabricApi;
import gg.norisk.serverapi.fabric.NrcFabricPlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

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
    public CompletableFuture<Optional<NrcFabricPlayer>> getNrc(ServerPlayer player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUUID());
    }

    @Override
    public CompletableFuture<Optional<NrcFabricPlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrcPlayer(uuid).thenApply(opt -> opt.map(this::wrap));
    }

    @Override
    public CompletableFuture<Boolean> isNrc(ServerPlayer player) {
        return player == null ? CompletableFuture.completedFuture(false) : isNrc(player.getUUID());
    }

    @Override
    public CompletableFuture<Boolean> isNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(false) : coreApi.isNrcPlayer(uuid);
    }

    @Override
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcFabricPlayer, T> handler) {
        coreApi.onPacket(type, (player, packet) -> handler.accept(wrap(player), packet));
    }
}
