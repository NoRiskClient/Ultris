package gg.norisk.serverapi.neoforge.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.neoforge.NoRiskNeoForgeApi;
import gg.norisk.serverapi.neoforge.NrcNeoForgePlayer;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class NoRiskNeoForgeApiImpl implements NoRiskNeoForgeApi {

    private static volatile NoRiskNeoForgeApiImpl instance;

    private final NoRiskServerApi coreApi;

    public NoRiskNeoForgeApiImpl(NoRiskServerApi coreApi) {
        this.coreApi = Objects.requireNonNull(coreApi, "coreApi");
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
    public Optional<NrcNeoForgePlayer> player(ServerPlayer player) {
        return player == null ? Optional.empty() : player(player.getUUID());
    }

    @Override
    public Optional<NrcNeoForgePlayer> player(UUID uuid) {
        return uuid == null ? Optional.empty() : coreApi.player(uuid).map(NrcNeoForgePlayer::new);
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
    public Collection<NrcNeoForgePlayer> players() {
        return coreApi.players().stream().map(NrcNeoForgePlayer::new).toList();
    }

    @Override
    public <T extends Packet> void on(Class<T> type, BiConsumer<NrcNeoForgePlayer, T> handler) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(handler, "handler");
        coreApi.on(type, (player, packet) -> handler.accept(new NrcNeoForgePlayer(player), packet));
    }

    @Override
    public void onJoin(Consumer<NrcNeoForgePlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onJoin(player -> handler.accept(new NrcNeoForgePlayer(player)));
    }

    @Override
    public void onQuit(Consumer<NrcNeoForgePlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onQuit(player -> handler.accept(new NrcNeoForgePlayer(player)));
    }
}
