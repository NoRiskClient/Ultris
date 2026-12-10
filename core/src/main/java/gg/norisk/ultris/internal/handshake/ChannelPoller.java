package gg.norisk.ultris.internal.handshake;

import gg.norisk.ultris.UltrisApi;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public final class ChannelPoller {
    public static final int WAIT_TICKS = 20 * 10;

    private final UltrisApi api;
    private final Map<UUID, Integer> awaiting = new ConcurrentHashMap<>();

    public ChannelPoller(UltrisApi api) {
        this.api = api;
    }

    public void join(UUID uuid) {
        awaiting.put(uuid, WAIT_TICKS);
    }

    public void quit(UUID uuid) {
        awaiting.remove(uuid);
        api.handleQuit(uuid);
    }

    public void tick(Predicate<UUID> channelRegistered) {
        if (awaiting.isEmpty()) {
            return;
        }
        for (UUID uuid : awaiting.keySet()) {
            if (channelRegistered.test(uuid)) {
                if (awaiting.remove(uuid) != null) {
                    api.handleChannelRegistered(uuid);
                }
            } else {
                awaiting.computeIfPresent(uuid, (key, ticks) -> ticks <= 0 ? null : ticks - 1);
            }
        }
    }
}
