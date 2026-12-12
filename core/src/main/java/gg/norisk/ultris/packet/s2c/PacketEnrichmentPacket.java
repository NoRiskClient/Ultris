package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Turns {@link gg.norisk.ultris.packet.c2s.PlayerActionPacket} reports on or off for this player. Off by default.
 *
 * @param enabled {@code true} to receive player actions
 */
@NrcPacket
public record PacketEnrichmentPacket(boolean enabled) implements Packet {
}
