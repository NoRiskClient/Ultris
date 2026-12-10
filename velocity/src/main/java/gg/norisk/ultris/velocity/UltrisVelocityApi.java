package gg.norisk.ultris.velocity;

import com.velocitypowered.api.proxy.Player;
import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.velocity.internal.UltrisVelocityApiImpl;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface UltrisVelocityApi {

    static UltrisVelocityApi get() {
        return UltrisVelocityApiImpl.get();
    }

    CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(Player player);

    CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(Player player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcVelocityPlayer, T> handler);
}
