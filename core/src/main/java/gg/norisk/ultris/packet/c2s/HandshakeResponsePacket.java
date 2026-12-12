package gg.norisk.ultris.packet.c2s;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.s2c.NrcPacket;

/**
 * The client's answer to {@link gg.norisk.ultris.packet.s2c.HandshakePacket}.
 *
 * @param protocolVersion  protocol the client picked from the supported versions
 * @param clientVersion    NoRisk Client version
 * @param minecraftVersion Minecraft version, e.g. {@code "1.21.11"}
 * @param loader           {@code "fabric"}, {@code "forge"} or {@code "neoforge"}
 * @param nrcPlus          whether the player has NoRisk Client+, {@code false} for clients that don't send it
 */
@NrcPacket
public record HandshakeResponsePacket(int protocolVersion, String clientVersion, String minecraftVersion, String loader, boolean nrcPlus) implements Packet {
}
