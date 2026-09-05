package gg.norisk.serverapi.internal.dispatch;

import gg.norisk.serverapi.NrcPlayer;
import gg.norisk.serverapi.Platform;
import gg.norisk.serverapi.packet.Packet;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

public final class PacketDispatcher {
    private final Platform platform;
    private final Map<Class<? extends Packet>, List<BiConsumer<NrcPlayer, Packet>>> handlers = new ConcurrentHashMap<>();

    public PacketDispatcher(Platform platform) {
        this.platform = platform;
    }

    @SuppressWarnings("unchecked")
    public <T extends Packet> void on(Class<T> packetClass, BiConsumer<NrcPlayer, T> handler) {
        handlers.computeIfAbsent(packetClass, ignored -> new CopyOnWriteArrayList<>())
                .add((BiConsumer<NrcPlayer, Packet>) handler);
    }

    public void dispatch(NrcPlayer player, Packet packet) {
        List<BiConsumer<NrcPlayer, Packet>> packetHandlers = handlers.get(packet.getClass());
        if (packetHandlers != null) {
            packetHandlers.forEach(handler -> invoke(() -> handler.accept(player, packet)));
        }
    }

    public void invoke(Runnable action) {
        try {
            action.run();
        } catch (Throwable throwable) {
            platform.warn("NoRisk Server API handler threw: " + throwable.getMessage());
        }
    }
}
