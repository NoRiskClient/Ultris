package gg.norisk.serverapi.packet.c2s;

import gg.norisk.serverapi.packet.Packet;

public record HandshakeResponsePacket(int protocolVersion, String clientVersion, String minecraftVersion, String loader) implements Packet {
}
