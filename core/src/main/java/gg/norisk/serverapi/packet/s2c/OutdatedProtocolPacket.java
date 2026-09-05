package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

import java.util.List;

public record OutdatedProtocolPacket(int clientProtocolVersion, int serverProtocolVersion, List<Integer> supportedProtocolVersions, String message) implements Packet {
}
