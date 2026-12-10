package gg.norisk.serverapi.neoforge.internal;

import gg.norisk.serverapi.UltrisApi;
import gg.norisk.serverapi.neoforge.UltrisNeoForgeApi;
import gg.norisk.serverapi.neoforge.NrcNeoForgePlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class UltrisNeoForgeApiImpl implements UltrisNeoForgeApi {

    private static volatile UltrisNeoForgeApiImpl instance;

    private final UltrisApi coreApi;

    public UltrisNeoForgeApiImpl(@NonNull UltrisApi coreApi) {
        this.coreApi = coreApi;
    }

    public static UltrisNeoForgeApiImpl create(UltrisApi coreApi) {
        UltrisNeoForgeApiImpl api = new UltrisNeoForgeApiImpl(coreApi);
        instance = api;
        return api;
    }

    public static UltrisNeoForgeApiImpl get() {
        UltrisNeoForgeApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("UltrisNeoForgeApi not initialized, is the ultris mod loaded?");
        }
        return current;
    }

    @Override
    public CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(ServerPlayer player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUUID());
    }

    @Override
    public CompletableFuture<Optional<NrcNeoForgePlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrcPlayer(uuid).thenApply(opt -> opt.map(NrcNeoForgePlayer::new));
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
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcNeoForgePlayer, T> handler) {
        coreApi.onPacket(type, (player, packet) -> handler.accept(new NrcNeoForgePlayer(player), packet));
    }
}
