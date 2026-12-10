package gg.norisk.ultris.forge;

import gg.norisk.ultris.forge.internal.UltrisForgeApiImpl;
import gg.norisk.ultris.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface UltrisForgeApi {

    static UltrisForgeApi get() {
        return UltrisForgeApiImpl.get();
    }

    CompletableFuture<Optional<NrcForgePlayer>> getNrc(ServerPlayer player);

    CompletableFuture<Optional<NrcForgePlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(ServerPlayer player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcForgePlayer, T> handler);
}
