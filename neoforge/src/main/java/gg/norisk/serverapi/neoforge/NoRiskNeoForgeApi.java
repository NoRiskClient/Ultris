package gg.norisk.serverapi.neoforge;

import gg.norisk.serverapi.neoforge.internal.NoRiskNeoForgeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface NoRiskNeoForgeApi {

    static NoRiskNeoForgeApi get() {
        return NoRiskNeoForgeApiImpl.get();
    }

    Optional<NrcNeoForgePlayer> player(ServerPlayer player);

    Optional<NrcNeoForgePlayer> player(UUID uuid);

    boolean isNrcPlayer(ServerPlayer player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcNeoForgePlayer> players();

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcNeoForgePlayer, T> handler);

    void onJoin(Consumer<NrcNeoForgePlayer> handler);

    void onQuit(Consumer<NrcNeoForgePlayer> handler);
}
