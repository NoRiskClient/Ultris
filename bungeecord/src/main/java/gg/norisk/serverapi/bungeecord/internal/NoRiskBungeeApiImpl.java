package gg.norisk.serverapi.bungeecord.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.bungeecord.NoRiskBungeeApi;
import gg.norisk.serverapi.bungeecord.NrcBungeePlayer;
import gg.norisk.serverapi.packet.Packet;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class NoRiskBungeeApiImpl implements NoRiskBungeeApi {

    private static volatile NoRiskBungeeApiImpl instance;

    private final NoRiskServerApi coreApi;

    public NoRiskBungeeApiImpl(NoRiskServerApi coreApi) {
        this.coreApi = Objects.requireNonNull(coreApi, "coreApi");
    }

    public static NoRiskBungeeApiImpl create(NoRiskServerApi coreApi) {
        NoRiskBungeeApiImpl api = new NoRiskBungeeApiImpl(coreApi);
        instance = api;
        return api;
    }

    public static NoRiskBungeeApiImpl get() {
        NoRiskBungeeApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("NoRiskBungeeApi not initialized, is the nrc-server-api BungeeCord plugin enabled?");
        }
        return current;
    }

    @Override
    public Optional<NrcBungeePlayer> player(ProxiedPlayer player) {
        if (player == null) {
            return Optional.empty();
        }
        return player(player.getUniqueId());
    }

    @Override
    public Optional<NrcBungeePlayer> player(UUID uuid) {
        if (uuid == null) {
            return Optional.empty();
        }
        return coreApi.player(uuid).map(NrcBungeePlayer::new);
    }

    @Override
    public boolean isNrcPlayer(ProxiedPlayer player) {
        return player != null && isNrcPlayer(player.getUniqueId());
    }

    @Override
    public boolean isNrcPlayer(UUID uuid) {
        return uuid != null && coreApi.isNrcPlayer(uuid);
    }

    @Override
    public Collection<NrcBungeePlayer> players() {
        return coreApi.players().stream().map(NrcBungeePlayer::new).toList();
    }

    @Override
    public <T extends Packet> void on(Class<T> type, BiConsumer<NrcBungeePlayer, T> handler) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(handler, "handler");
        coreApi.on(type, (player, packet) -> handler.accept(new NrcBungeePlayer(player), packet));
    }

    @Override
    public void onJoin(Consumer<NrcBungeePlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onJoin(player -> handler.accept(new NrcBungeePlayer(player)));
    }

    @Override
    public void onQuit(Consumer<NrcBungeePlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onQuit(player -> handler.accept(new NrcBungeePlayer(player)));
    }
}
