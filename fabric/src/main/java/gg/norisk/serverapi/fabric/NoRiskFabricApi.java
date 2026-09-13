package gg.norisk.serverapi.fabric;

import gg.norisk.serverapi.fabric.internal.NoRiskFabricApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskFabricApi {

    static NoRiskFabricApi get() {
        return NoRiskFabricApiImpl.get();
    }

    CompletableFuture<Optional<NrcFabricPlayer>> getNrc(ServerPlayer player);

    CompletableFuture<Optional<NrcFabricPlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(ServerPlayer player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcFabricPlayer, T> handler);
}
