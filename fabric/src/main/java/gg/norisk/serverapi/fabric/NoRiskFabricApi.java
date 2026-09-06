package gg.norisk.serverapi.fabric;

import gg.norisk.serverapi.fabric.internal.NoRiskFabricApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface NoRiskFabricApi {

    static NoRiskFabricApi get() {
        return NoRiskFabricApiImpl.get();
    }

    Optional<NrcFabricPlayer> player(ServerPlayer player);

    Optional<NrcFabricPlayer> player(UUID uuid);

    boolean isNrcPlayer(ServerPlayer player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcFabricPlayer> players();

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcFabricPlayer, T> handler);

    void onJoin(Consumer<NrcFabricPlayer> handler);

    void onQuit(Consumer<NrcFabricPlayer> handler);
}
