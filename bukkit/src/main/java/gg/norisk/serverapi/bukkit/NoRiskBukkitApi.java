package gg.norisk.serverapi.bukkit;

import gg.norisk.serverapi.bukkit.internal.NoRiskBukkitApiImpl;
import gg.norisk.serverapi.packet.Packet;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public interface NoRiskBukkitApi {

    static NoRiskBukkitApi get() {
        return NoRiskBukkitApiImpl.get();
    }

    Optional<NrcBukkitPlayer> player(Player player);

    Optional<NrcBukkitPlayer> player(UUID uuid);

    boolean isNrcPlayer(Player player);

    boolean isNrcPlayer(UUID uuid);

    Collection<NrcBukkitPlayer> players();

    <T extends Packet> void on(Class<T> type, BiConsumer<NrcBukkitPlayer, T> handler);

    void onJoin(Consumer<NrcBukkitPlayer> handler);

    void onQuit(Consumer<NrcBukkitPlayer> handler);
}
