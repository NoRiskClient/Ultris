package gg.norisk.serverapi.bukkit.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.bukkit.NoRiskBukkitApi;
import gg.norisk.serverapi.bukkit.NrcBukkitPlayer;
import gg.norisk.serverapi.packet.Packet;
import lombok.NonNull;
import org.bukkit.entity.Player;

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
    public CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(Player player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUniqueId());
    }

    @Override
    public CompletableFuture<Optional<NrcBukkitPlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrcPlayer(uuid).thenApply(opt -> opt.map(NrcBukkitPlayer::new));
    }

    @Override
    public CompletableFuture<Boolean> isNrc(Player player) {
        return player == null ? CompletableFuture.completedFuture(false) : isNrc(player.getUniqueId());
    }

    @Override
    public CompletableFuture<Boolean> isNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(false) : coreApi.isNrcPlayer(uuid);
    }

    @Override
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcBukkitPlayer, T> handler) {
        coreApi.onPacket(type, (player, packet) -> handler.accept(new NrcBukkitPlayer(player), packet));
    }
}
