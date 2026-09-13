package gg.norisk.serverapi.velocity;

import com.velocitypowered.api.proxy.Player;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.velocity.internal.NoRiskVelocityApiImpl;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public interface NoRiskVelocityApi {

    static NoRiskVelocityApi get() {
        return NoRiskVelocityApiImpl.get();
    }

    CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(Player player);

    CompletableFuture<Optional<NrcVelocityPlayer>> getNrc(UUID uuid);

    CompletableFuture<Boolean> isNrc(Player player);

    CompletableFuture<Boolean> isNrc(UUID uuid);

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcVelocityPlayer, T> handler);
}
