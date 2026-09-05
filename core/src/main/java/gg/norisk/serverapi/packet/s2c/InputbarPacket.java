package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

public record InputbarPacket(String header, String placeholder, int maxLength) implements Packet {
}
