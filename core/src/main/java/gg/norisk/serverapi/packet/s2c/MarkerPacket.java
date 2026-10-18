package gg.norisk.serverapi.packet.s2c;

import java.awt.*;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.Dimension;
import gg.norisk.serverapi.packet.model.Coordinates;

/**
 * Shows a coloured marker with its distance at a position in a dimension, for example to
 * point at an objective. Markers are removed when the player leaves the server.
 *
 * @param coordinates position of the marker in world coordinates
 * @param dimension   dimension the marker belongs to
 * @param color       marker colour
 */
@NrcPacket
public record MarkerPacket(Coordinates coordinates, Dimension dimension, Color color) implements Packet {
}
