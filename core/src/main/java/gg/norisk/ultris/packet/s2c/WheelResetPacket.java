package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes every wheel entry added by {@link WheelPacket}.
 */
@NrcPacket
public record WheelResetPacket() implements Packet {
}
