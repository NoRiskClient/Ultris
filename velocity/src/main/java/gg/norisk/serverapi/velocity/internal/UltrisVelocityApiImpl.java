package gg.norisk.serverapi.velocity.internal;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import gg.norisk.serverapi.UltrisApi;
import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.velocity.UltrisVelocityApi;
import gg.norisk.serverapi.velocity.NrcVelocityPlayer;
import lombok.NonNull;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public final class UltrisVelocityApiImpl implements UltrisVelocityApi {

    private static volatile UltrisVelocityApiImpl instance;

    private final UltrisApi coreApi;
    private final ProxyServer proxy;

    public UltrisVelocityApiImpl(@NonNull UltrisApi coreApi, @NonNull ProxyServer proxy) {
        this.coreApi = coreApi;
        this.proxy = proxy;
    }

    public static UltrisVelocityApiImpl create(UltrisApi coreApi, ProxyServer proxy) {
        UltrisVelocityApiImpl api = new UltrisVelocityApiImpl(coreApi, proxy);
        instance = api;
        return api;
    }

    public static UltrisVelocityApiImpl get() {
        UltrisVelocityApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("UltrisVelocityApi not initialized, is the Ultris Velocity plugin enabled?");
        }
        return current;
    }

    private NrcVelocityPlayer wrap(NrcPlayer player) {
        return new NrcVelocityPlayer(player, proxy);
    }

    @Override
    public CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(Player player) {
        return player == null ? CompletableFuture.completedFuture(Optional.empty()) : getNrc(player.getUniqueId());
    }

    @Override
    public CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(UUID uuid) {
        return uuid == null ? CompletableFuture.completedFuture(Optional.empty()) : coreApi.getNrcPlayer(uuid).thenApply(opt -> opt.map(this::wrap));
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
    public <T extends Packet> void on(@NonNull Class<T> type, @NonNull BiConsumer<NrcVelocityPlayer, T> handler) {
        coreApi.onPacket(type, (player, packet) -> handler.accept(wrap(player), packet));
    }
}
