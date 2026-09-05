package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

import java.util.List;

public record HandshakePacket(int protocolVersion, List<Integer> supportedProtocolVersions, String apiVersion) implements Packet {
}
