package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes every border added by {@link BorderPacket}.
 */
@NrcPacket
public record BorderResetPacket() implements Packet {
}
