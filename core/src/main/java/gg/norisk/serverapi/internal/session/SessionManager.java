package gg.norisk.serverapi.internal.session;

import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.packet.model.InstalledMod;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SessionManager {
    private final Map<UUID, NrcPlayer> players = new ConcurrentHashMap<>();
    private final Map<UUID, List<InstalledMod>> mods = new ConcurrentHashMap<>();

    public Optional<NrcPlayer> player(UUID uuid) {
        return Optional.ofNullable(players.get(uuid));
    }

    public void add(NrcPlayer player) {
        players.put(player.uuid(), player);
    }

    public List<InstalledMod> mods(UUID uuid) {
        return mods.getOrDefault(uuid, List.of());
    }

    public void mods(UUID uuid, List<InstalledMod> installed) {
        mods.put(uuid, installed == null ? List.of() : List.copyOf(installed));
    }

    public NrcPlayer remove(UUID uuid) {
        mods.remove(uuid);
        return players.remove(uuid);
    }
}
