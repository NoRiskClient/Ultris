package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

public record WheelPacket(String name, String command) implements Packet {
}
