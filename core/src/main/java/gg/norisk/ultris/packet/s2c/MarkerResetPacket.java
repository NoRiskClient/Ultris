package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes every marker added by {@link MarkerPacket}.
 */
@NrcPacket
public record MarkerResetPacket() implements Packet {
}
