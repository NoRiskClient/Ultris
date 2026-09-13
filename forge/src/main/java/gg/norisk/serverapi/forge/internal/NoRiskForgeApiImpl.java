package gg.norisk.serverapi.forge.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.forge.NoRiskForgeApi;
import gg.norisk.serverapi.forge.NrcForgePlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import net.minecraft.server.level.ServerPlayer;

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
