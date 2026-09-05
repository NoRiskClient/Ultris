package gg.norisk.serverapi.internal.request;

import gg.norisk.serverapi.packet.Packet;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public final class RequestTracker {
    private final Map<String, CompletableFuture<Packet>> pending = new ConcurrentHashMap<>();
    private final long timeout;

    public RequestTracker(long timeout) {
        this.timeout = timeout;
    }

    public String register(CompletableFuture<Packet> future) {
        String id = UUID.randomUUID().toString();
        pending.put(id, future);
        future.orTimeout(timeout, TimeUnit.SECONDS).whenComplete((result, error) -> pending.remove(id));
        return id;
    }

    public boolean complete(String id, Packet packet) {
        CompletableFuture<Packet> future = pending.remove(id);
        return future != null && future.complete(packet);
    }
}
