package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes a wheel entry added by {@link WheelPacket}.
 *
 * @param name label of the entry
 */
@NrcPacket
public record WheelRemovePacket(String name) implements Packet {
}
