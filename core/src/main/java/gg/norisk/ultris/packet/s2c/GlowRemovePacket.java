package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

import java.util.UUID;

/**
 * Removes the glow added by {@link GlowPacket}.
 *
 * @param player UUID of the player
 */
@NrcPacket
public record GlowRemovePacket(UUID player) implements Packet {
}
