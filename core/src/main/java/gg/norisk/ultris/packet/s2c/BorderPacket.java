package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.model.Coordinates;
import gg.norisk.ultris.packet.model.Dimension;

import java.awt.Color;

/**
 * Shows a coloured wall around an area, for example an arena. Sending it again with the same id replaces it. The client only draws it, it does not block movement.
 *
 * @param id        border id, used to replace or remove it
 * @param dimension dimension the border belongs to
 * @param min       corner with the lowest x and z, y is ignored
 * @param max       corner with the highest x and z, y is ignored
 * @param color     wall colour
 */
@NrcPacket
public record BorderPacket(String id, Dimension dimension, Coordinates min, Coordinates max, Color color) implements Packet {
}
