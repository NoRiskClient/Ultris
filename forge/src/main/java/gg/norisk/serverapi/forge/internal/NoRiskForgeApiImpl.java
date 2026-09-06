package gg.norisk.serverapi.forge.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.forge.NoRiskForgeApi;
import gg.norisk.serverapi.forge.NrcForgePlayer;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class NoRiskForgeApiImpl implements NoRiskForgeApi {

    private static volatile NoRiskForgeApiImpl instance;

    private final NoRiskServerApi coreApi;

    public NoRiskForgeApiImpl(NoRiskServerApi coreApi) {
        this.coreApi = Objects.requireNonNull(coreApi, "coreApi");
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
    public Optional<NrcForgePlayer> player(ServerPlayer player) {
        return player == null ? Optional.empty() : player(player.getUUID());
    }

    @Override
    public Optional<NrcForgePlayer> player(UUID uuid) {
        return uuid == null ? Optional.empty() : coreApi.player(uuid).map(NrcForgePlayer::new);
    }

    @Override
    public boolean isNrcPlayer(ServerPlayer player) {
        return player != null && isNrcPlayer(player.getUUID());
    }

    @Override
    public boolean isNrcPlayer(UUID uuid) {
        return uuid != null && coreApi.isNrcPlayer(uuid);
    }

    @Override
    public Collection<NrcForgePlayer> players() {
        return coreApi.players().stream().map(NrcForgePlayer::new).toList();
    }

    @Override
    public <T extends Packet> void on(Class<T> type, BiConsumer<NrcForgePlayer, T> handler) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(handler, "handler");
        coreApi.on(type, (player, packet) -> handler.accept(new NrcForgePlayer(player), packet));
    }

    @Override
    public void onJoin(Consumer<NrcForgePlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onJoin(player -> handler.accept(new NrcForgePlayer(player)));
    }

    @Override
    public void onQuit(Consumer<NrcForgePlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onQuit(player -> handler.accept(new NrcForgePlayer(player)));
    }
}
