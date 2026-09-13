package gg.norisk.serverapi.internal.session;

import gg.norisk.serverapi.NrcPlayer;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SessionManager {
    private final Map<UUID, NrcPlayer> players = new ConcurrentHashMap<>();

    public Optional<NrcPlayer> player(UUID uuid) {
        return Optional.ofNullable(players.get(uuid));
    }

    public boolean contains(UUID uuid) {
        return players.containsKey(uuid);
    }

    public Collection<NrcPlayer> players() {
        return Collections.unmodifiableCollection(players.values());
    }

    public void add(NrcPlayer player) {
        players.put(player.uuid(), player);
    }

    public NrcPlayer remove(UUID uuid) {
        return players.remove(uuid);
    }
}
