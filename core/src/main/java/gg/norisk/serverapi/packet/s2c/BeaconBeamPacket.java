package gg.norisk.serverapi.packet.s2c;

import java.awt.*;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.Dimension;
import gg.norisk.serverapi.packet.model.Coordinates;

/**
 * Renders a coloured beacon beam at a position in a dimension, for example to mark an
 * objective or a waypoint.
 *
 * @param coordinates       position of the beam base in world coordinates
 * @param dimension dimension the beam belongs to
 * @param color     beam colour
 */
@NrcPacket
public record BeaconBeamPacket(Coordinates coordinates, Dimension dimension, Color color) implements Packet {
}
