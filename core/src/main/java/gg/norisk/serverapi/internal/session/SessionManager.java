package gg.norisk.serverapi.internal.session;

import gg.norisk.serverapi.NrcPlayer;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class SessionManager {
    private final Map<UUID, NrcPlayer> players = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<Consumer<NrcPlayer>> joinHandlers = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<Consumer<NrcPlayer>> quitHandlers = new CopyOnWriteArrayList<>();

    public Optional<NrcPlayer> player(UUID uuid) {
        return Optional.ofNullable(players.get(uuid));
    }

    public boolean contains(UUID uuid) {
        return players.containsKey(uuid);
    }

    public Collection<NrcPlayer> players() {
        return Collections.unmodifiableCollection(players.values());
    }

    public void addJoinHandler(Consumer<NrcPlayer> handler) {
        joinHandlers.add(handler);
    }

    public void addQuitHandler(Consumer<NrcPlayer> handler) {
        quitHandlers.add(handler);
    }

    public void join(NrcPlayer player, Consumer<Consumer<NrcPlayer>> invoke) {
        players.put(player.uuid(), player);
        joinHandlers.forEach(handler -> invoke.accept(handler));
    }

    public void quit(UUID uuid, BiConsumer<Consumer<NrcPlayer>, NrcPlayer> invoke) {
        NrcPlayer player = players.remove(uuid);
        if (player != null) {
            quitHandlers.forEach(handler -> invoke.accept(handler, player));
        }
    }
}
