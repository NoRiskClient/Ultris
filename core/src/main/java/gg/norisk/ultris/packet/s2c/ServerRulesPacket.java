package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Rules the client enforces while the player is on this server. A {@code null} value leaves the client setting alone.
 *
 * @param maxBrightness      highest gamma the client may use, {@code 1.0} is vanilla bright, may be {@code null}
 * @param disableChunkReload {@code true} blocks the F3+A chunk reload
 */
@NrcPacket
public record ServerRulesPacket(Double maxBrightness, boolean disableChunkReload) implements Packet {
}
