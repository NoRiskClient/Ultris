package gg.norisk.ultris.packet.s2c;

import java.awt.*;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.model.Dimension;
import gg.norisk.ultris.packet.model.Coordinates;

/**
 * Shows a beacon beam in the marker colour at a position in a dimension, for example to
 * point at an objective. Sending a marker at the same block again recolours it. Markers are
 * removed when the player leaves the server.
 *
 * @param coordinates position of the marker in world coordinates
 * @param dimension   dimension the marker belongs to
 * @param color       marker colour
 */
@NrcPacket
public record MarkerPacket(Coordinates coordinates, Dimension dimension, Color color) implements Packet {
}
