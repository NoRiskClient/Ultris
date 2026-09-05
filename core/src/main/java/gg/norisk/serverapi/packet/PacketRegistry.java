package gg.norisk.serverapi.packet;

import gg.norisk.serverapi.packet.c2s.AckPacket;
import gg.norisk.serverapi.packet.c2s.HandshakeResponsePacket;
import gg.norisk.serverapi.packet.c2s.InputbarResponsePacket;
import gg.norisk.serverapi.packet.s2c.BeaconBeamPacket;
import gg.norisk.serverapi.packet.s2c.GamemodePacket;
import gg.norisk.serverapi.packet.s2c.HandshakePacket;
import gg.norisk.serverapi.packet.s2c.InputbarPacket;
import gg.norisk.serverapi.packet.s2c.ModuleDeactivatePacket;
import gg.norisk.serverapi.packet.s2c.OutdatedProtocolPacket;
import gg.norisk.serverapi.packet.s2c.ToastPacket;
import gg.norisk.serverapi.packet.s2c.WheelPacket;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PacketRegistry {

    private static final Map<String, Class<? extends Packet>> BY_TYPE = new ConcurrentHashMap<>();
    private static final Map<Class<? extends Packet>, String> BY_CLASS = new ConcurrentHashMap<>();

    static {
        register("handshake", HandshakePacket.class);
        register("handshake_response", HandshakeResponsePacket.class);
        register("outdated_protocol", OutdatedProtocolPacket.class);
        register("ack", AckPacket.class);
        register("toast", ToastPacket.class);
        register("gamemode", GamemodePacket.class);
        register("module_deactivate", ModuleDeactivatePacket.class);
        register("wheel", WheelPacket.class);
        register("inputbar", InputbarPacket.class);
        register("inputbar_response", InputbarResponsePacket.class);
        register("beacon_beam", BeaconBeamPacket.class);
    }

    private PacketRegistry() {
    }

    public static void register(String type, Class<? extends Packet> packetClass) {
        Class<? extends Packet> previous = BY_TYPE.putIfAbsent(type, packetClass);
        if (previous != null && previous != packetClass) {
            throw new IllegalArgumentException("Packet type '" + type + "' already bound to " + previous.getName());
        }
        BY_CLASS.put(packetClass, type);
    }

    public static Class<? extends Packet> classOf(String type) {
        return BY_TYPE.get(type);
    }

    public static String typeOf(Class<? extends Packet> packetClass) {
        String type = BY_CLASS.get(packetClass);
        if (type == null) {
            throw new IllegalArgumentException("Unregistered packet class " + packetClass.getName());
        }
        return type;
    }
}
