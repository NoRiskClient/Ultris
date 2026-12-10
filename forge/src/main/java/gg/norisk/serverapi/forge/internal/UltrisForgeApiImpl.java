package gg.norisk.serverapi.forge.internal;

import gg.norisk.serverapi.UltrisApi;
import gg.norisk.serverapi.forge.UltrisForgeApi;
import gg.norisk.serverapi.forge.NrcForgePlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class UltrisForgeApiImpl implements UltrisForgeApi {

    private static volatile UltrisForgeApiImpl instance;

    private final UltrisApi coreApi;

    public UltrisForgeApiImpl(@NonNull UltrisApi coreApi) {
        this.coreApi = coreApi;
    }

    public static UltrisForgeApiImpl create(UltrisApi coreApi) {
        UltrisForgeApiImpl api = new UltrisForgeApiImpl(coreApi);
        instance = api;
        return api;
    }

    public static UltrisForgeApiImpl get() {
        UltrisForgeApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("UltrisForgeApi not initialized, is the ultris mod loaded?");
        }
        return current;
    }

    @Override
    public CompletableFuture<Optional<NrcForgePlayer>> getNrc(ServerPlayer player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUUID());
    }

    @Override
    public CompletableFuture<Optional<NrcForgePlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrcPlayer(uuid).thenApply(opt -> opt.map(NrcForgePlayer::new));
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
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcForgePlayer, T> handler) {
        coreApi.onPacket(type, (player, packet) -> handler.accept(new NrcForgePlayer(player), packet));
    }
}
