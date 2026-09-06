package gg.norisk.serverapi.velocity.internal;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.velocity.NoRiskVelocityApi;
import gg.norisk.serverapi.velocity.NrcVelocityPlayer;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class NoRiskVelocityApiImpl implements NoRiskVelocityApi {

    private static volatile NoRiskVelocityApiImpl instance;

    private final NoRiskServerApi coreApi;
    private final ProxyServer proxy;

    public NoRiskVelocityApiImpl(NoRiskServerApi coreApi, ProxyServer proxy) {
        this.coreApi = Objects.requireNonNull(coreApi, "coreApi");
        this.proxy = Objects.requireNonNull(proxy, "proxy");
    }

    public static NoRiskVelocityApiImpl create(NoRiskServerApi coreApi, ProxyServer proxy) {
        NoRiskVelocityApiImpl api = new NoRiskVelocityApiImpl(coreApi, proxy);
        instance = api;
        return api;
    }

    public static NoRiskVelocityApiImpl get() {
        NoRiskVelocityApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("NoRiskVelocityApi not initialized, is the nrc-server-api Velocity plugin enabled?");
        }
        return current;
    }

    private NrcVelocityPlayer wrap(NrcPlayer player) {
        return new NrcVelocityPlayer(player, proxy);
    }

    @Override
    public Optional<NrcVelocityPlayer> player(Player player) {
        return player == null ? Optional.empty() : player(player.getUniqueId());
    }

    @Override
    public Optional<NrcVelocityPlayer> player(UUID uuid) {
        return uuid == null ? Optional.empty() : coreApi.player(uuid).map(this::wrap);
    }

    @Override
    public boolean isNrcPlayer(Player player) {
        return player != null && isNrcPlayer(player.getUniqueId());
    }

    @Override
    public boolean isNrcPlayer(UUID uuid) {
        return uuid != null && coreApi.isNrcPlayer(uuid);
    }

    @Override
    public Collection<NrcVelocityPlayer> players() {
        return coreApi.players().stream().map(this::wrap).toList();
    }

    @Override
    public <T extends Packet> void on(Class<T> type, BiConsumer<NrcVelocityPlayer, T> handler) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(handler, "handler");
        coreApi.on(type, (player, packet) -> handler.accept(wrap(player), packet));
    }

    @Override
    public void onJoin(Consumer<NrcVelocityPlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onJoin(player -> handler.accept(wrap(player)));
    }

    @Override
    public void onQuit(Consumer<NrcVelocityPlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onQuit(player -> handler.accept(wrap(player)));
    }
}
