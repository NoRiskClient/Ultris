package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes every cooldown added by {@link CooldownPacket}.
 */
@NrcPacket
public record CooldownResetPacket() implements Packet {
}
