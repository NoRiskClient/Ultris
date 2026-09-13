package gg.norisk.serverapi.neoforge.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.neoforge.NoRiskNeoForgeApi;
import gg.norisk.serverapi.neoforge.NrcNeoForgePlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class NoRiskNeoForgeApiImpl implements NoRiskNeoForgeApi {

    private static volatile NoRiskNeoForgeApiImpl instance;

    private final NoRiskServerApi coreApi;

    public NoRiskNeoForgeApiImpl(@NonNull NoRiskServerApi coreApi) {
        this.coreApi = coreApi;
    }

    public static NoRiskNeoForgeApiImpl create(NoRiskServerApi coreApi) {
        NoRiskNeoForgeApiImpl api = new NoRiskNeoForgeApiImpl(coreApi);
        instance = api;
        return api;
    }

    public static NoRiskNeoForgeApiImpl get() {
        NoRiskNeoForgeApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("NoRiskNeoForgeApi not initialized, is the nrc_server_api mod loaded?");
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
