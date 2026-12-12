package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes a cooldown added by {@link CooldownPacket}.
 *
 * @param id cooldown id
 */
@NrcPacket
public record CooldownRemovePacket(String id) implements Packet {
}
