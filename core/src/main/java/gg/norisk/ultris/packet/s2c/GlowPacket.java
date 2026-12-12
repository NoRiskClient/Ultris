package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

import java.awt.Color;
import java.util.UUID;

/**
 * Makes a player glow in a colour for this client only. Sending it again changes the colour.
 *
 * @param player UUID of the player that should glow
 * @param color  outline colour
 */
@NrcPacket
public record GlowPacket(UUID player, Color color) implements Packet {
}
