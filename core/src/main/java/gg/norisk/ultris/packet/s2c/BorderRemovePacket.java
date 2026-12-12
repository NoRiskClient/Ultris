package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes a border added by {@link BorderPacket}.
 *
 * @param id border id
 */
@NrcPacket
public record BorderRemovePacket(String id) implements Packet {
}
