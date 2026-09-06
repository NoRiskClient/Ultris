package gg.norisk.serverapi.fabric.internal;

import gg.norisk.serverapi.NoRiskServerApi;
import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.fabric.NoRiskFabricApi;
import gg.norisk.serverapi.fabric.NrcFabricPlayer;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class NoRiskFabricApiImpl implements NoRiskFabricApi {

    private static volatile NoRiskFabricApiImpl instance;

    private final NoRiskServerApi coreApi;
    private final Supplier<MinecraftServer> server;

    public NoRiskFabricApiImpl(NoRiskServerApi coreApi, Supplier<MinecraftServer> server) {
        this.coreApi = Objects.requireNonNull(coreApi, "coreApi");
        this.server = Objects.requireNonNull(server, "server");
    }

    public static NoRiskFabricApiImpl create(NoRiskServerApi coreApi, Supplier<MinecraftServer> server) {
        NoRiskFabricApiImpl api = new NoRiskFabricApiImpl(coreApi, server);
        instance = api;
        return api;
    }

    public static NoRiskFabricApiImpl get() {
        NoRiskFabricApiImpl current = instance;
        if (current == null) {
            throw new IllegalStateException("NoRiskFabricApi not initialized, is the nrc-server-api Fabric mod loaded?");
        }
        return current;
    }

    private NrcFabricPlayer wrap(NrcPlayer player) {
        return new NrcFabricPlayer(player, server);
    }

    @Override
    public Optional<NrcFabricPlayer> player(ServerPlayer player) {
        return player == null ? Optional.empty() : player(player.getUUID());
    }

    @Override
    public Optional<NrcFabricPlayer> player(UUID uuid) {
        return uuid == null ? Optional.empty() : coreApi.player(uuid).map(this::wrap);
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
    public Collection<NrcFabricPlayer> players() {
        return coreApi.players().stream().map(this::wrap).toList();
    }

    @Override
    public <T extends Packet> void on(Class<T> type, BiConsumer<NrcFabricPlayer, T> handler) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(handler, "handler");
        coreApi.on(type, (player, packet) -> handler.accept(wrap(player), packet));
    }

    @Override
    public void onJoin(Consumer<NrcFabricPlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onJoin(player -> handler.accept(wrap(player)));
    }

    @Override
    public void onQuit(Consumer<NrcFabricPlayer> handler) {
        Objects.requireNonNull(handler, "handler");
        coreApi.onQuit(player -> handler.accept(wrap(player)));
    }
}
