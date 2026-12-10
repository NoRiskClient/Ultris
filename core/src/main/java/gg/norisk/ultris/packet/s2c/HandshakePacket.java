package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

import java.util.List;

/**
 * First packet on the wire. The server sends it as soon as the client registers the
 * {@code ultris:nrc} channel. The client answers with a
 * {@link gg.norisk.ultris.packet.c2s.HandshakeResponsePacket}.
 *
 * @param protocolVersion           protocol the server is running, see {@link gg.norisk.ultris.UltrisApi#PROTOCOL_VERSION}
 * @param supportedProtocolVersions every protocol version the server accepts in a handshake response
 * @param apiVersion                full API version in {@code <protocol>.<major>.<minor>} form, e.g. {@code "1.0.0"}
 */
@NrcPacket
public record HandshakePacket(int protocolVersion, List<Integer> supportedProtocolVersions, String apiVersion) implements Packet {
}
