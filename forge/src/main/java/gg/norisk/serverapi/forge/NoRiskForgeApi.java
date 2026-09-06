package gg.norisk.serverapi.forge;

import gg.norisk.serverapi.forge.internal.NoRiskForgeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface NoRiskForgeApi {

    static NoRiskForgeApi get() {
        return NoRiskForgeApiImpl.get();
    }

    Optional<NrcForgePlayer> player(ServerPlayer player);

    Optional<NrcForgePlayer> player(UUID uuid);

    boolean isNrcPlayer(ServerPlayer player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcForgePlayer> players();

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcForgePlayer, T> handler);

    void onJoin(Consumer<NrcForgePlayer> handler);

    void onQuit(Consumer<NrcForgePlayer> handler);
}
