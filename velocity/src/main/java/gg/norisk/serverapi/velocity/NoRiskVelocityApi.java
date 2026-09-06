package gg.norisk.serverapi.velocity;

import com.velocitypowered.api.proxy.Player;
import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.velocity.internal.NoRiskVelocityApiImpl;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface NoRiskVelocityApi {

    static NoRiskVelocityApi get() {
        return NoRiskVelocityApiImpl.get();
    }

    Optional<NrcVelocityPlayer> player(Player player);

    Optional<NrcVelocityPlayer> player(UUID uuid);

    boolean isNrcPlayer(Player player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcVelocityPlayer> players();

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcVelocityPlayer, T> handler);

    void onJoin(Consumer<NrcVelocityPlayer> handler);

    void onQuit(Consumer<NrcVelocityPlayer> handler);
}
