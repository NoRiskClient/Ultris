package gg.norisk.serverapi.packet.c2s;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.s2c.NrcPacket;

@NrcPacket
public record HandshakeResponsePacket(int protocolVersion, String clientVersion, String minecraftVersion, String loader) implements Packet {
}
