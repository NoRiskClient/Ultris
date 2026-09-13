package gg.norisk.serverapi.forge;

import gg.norisk.serverapi.forge.internal.NoRiskForgeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskForgeApi {

    static NoRiskForgeApi get() {
        return NoRiskForgeApiImpl.get();
    }

    CompletableFuture<Optional<NrcForgePlayer>> getNrc(ServerPlayer player);

    CompletableFuture<Optional<NrcForgePlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(ServerPlayer player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcForgePlayer, T> handler);
}
