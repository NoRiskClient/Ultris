package gg.norisk.ultris.packet.c2s;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.s2c.NrcPacket;

@NrcPacket
public record HandshakeResponsePacket(int protocolVersion, String clientVersion, String minecraftVersion, String loader) implements Packet {
}
