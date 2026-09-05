package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

import java.util.List;

/**
 * Sent instead of accepting the handshake when the client offered a protocol version the
 * server does not support. The client should show {@code message} to the player and stop
 * using the channel for this session. No {@link gg.norisk.serverapi.NrcPlayer} is created.
 *
 * @param clientProtocolVersion     what the client offered
 * @param serverProtocolVersion     what the server runs
 * @param supportedProtocolVersions what the server would have accepted
 * @param message                   human readable explanation, safe to display as-is
 */
public record OutdatedProtocolPacket(int clientProtocolVersion, int serverProtocolVersion, List<Integer> supportedProtocolVersions, String message) implements Packet {
}
