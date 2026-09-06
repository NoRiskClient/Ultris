package gg.norisk.serverapi.bungeecord;

import gg.norisk.serverapi.bungeecord.internal.NoRiskBungeeApiImpl;
import gg.norisk.serverapi.packet.Packet;
import net.md_5.bungee.api.connection.ProxiedPlayer;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface NoRiskBungeeApi {

    static NoRiskBungeeApi get() {
        return NoRiskBungeeApiImpl.get();
    }

    Optional<NrcBungeePlayer> player(ProxiedPlayer player);

    Optional<NrcBungeePlayer> player(UUID uuid);

    boolean isNrcPlayer(ProxiedPlayer player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcBungeePlayer> players();

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcBungeePlayer, T> handler);

    void onJoin(Consumer<NrcBungeePlayer> handler);

    void onQuit(Consumer<NrcBungeePlayer> handler);
}
