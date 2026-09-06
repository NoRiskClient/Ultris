package gg.norisk.serverapi.bukkit.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.bukkit.NoRiskBukkitApi;
import gg.norisk.serverapi.bukkit.NrcBukkitPlayer;
import gg.norisk.serverapi.packet.Packet;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class NoRiskBukkitApiImpl implements NoRiskBukkitApi {

    private static volatile NoRiskBukkitApiImpl instance;

    private final NoRiskServerApi coreApi;

    public NoRiskBukkitApiImpl(NoRiskServerApi coreApi) {
        this.coreApi = Objects.requireNonNull(coreApi, "coreApi");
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
    public Optional<NrcBukkitPlayer> player(Player player) {
        return player == null ? Optional.empty() : player(player.getUniqueId());
    }

    @Override
    public Optional<NrcBukkitPlayer> player(UUID uuid) {
        return uuid == null ? Optional.empty() : coreApi.player(uuid).map(NrcBukkitPlayer::new);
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
    public Collection<NrcBukkitPlayer> players() {
        return coreApi.players().stream().map(NrcBukkitPlayer::new).toList();
    }

    @Override
    public <T extends Packet> void on(Class<T> type, BiConsumer<NrcBukkitPlayer, T> handler) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(handler, "handler");
        coreApi.on(type, (player, packet) -> handler.accept(new NrcBukkitPlayer(player), packet));
    }

    @Override
    public void onJoin(Consumer<NrcBukkitPlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onJoin(player -> handler.accept(new NrcBukkitPlayer(player)));
    }

    @Override
    public void onQuit(Consumer<NrcBukkitPlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onQuit(player -> handler.accept(new NrcBukkitPlayer(player)));
    }
}
