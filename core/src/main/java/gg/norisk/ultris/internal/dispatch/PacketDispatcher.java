package gg.norisk.ultris.internal.dispatch;

import gg.norisk.ultris.NrcPlayer;
import gg.norisk.ultris.packet.Packet;
import lombok.extern.java.Log;

import java.util.logging.Level;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

@Log
public final class PacketDispatcher {
    private final Map<Class<? extends Packet>, List<BiConsumer<NrcPlayer, Packet>>> handlers = new ConcurrentHashMap<>();

    public PacketDispatcher() {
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
            log.log(Level.WARNING, "Ultris handler threw: " + throwable.getMessage(), throwable);
        }
    }
}
