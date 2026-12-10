package gg.norisk.serverapi.fabric.internal;

import gg.norisk.serverapi.UltrisApi;
import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.fabric.UltrisFabricApi;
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

public final class UltrisFabricApiImpl implements UltrisFabricApi {

    private static volatile UltrisFabricApiImpl instance;

    private final UltrisApi coreApi;
    private final Supplier<MinecraftServer> server;

    public UltrisFabricApiImpl(@NonNull UltrisApi coreApi, @NonNull Supplier<MinecraftServer> server) {
        this.coreApi = coreApi;
        this.server = server;
    }

    public static UltrisFabricApiImpl create(UltrisApi coreApi, Supplier<MinecraftServer> server) {
        UltrisFabricApiImpl api = new UltrisFabricApiImpl(coreApi, server);
        instance = api;
        return api;
    }

    public static UltrisFabricApiImpl get() {
        UltrisFabricApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("UltrisFabricApi not initialized, is the Ultris Fabric mod loaded?");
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
