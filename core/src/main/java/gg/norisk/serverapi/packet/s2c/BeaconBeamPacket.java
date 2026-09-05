package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.Dimension;
import gg.norisk.serverapi.packet.model.RGBColor;
import gg.norisk.serverapi.packet.model.XYZ;

/**
 * Renders a coloured beacon beam at a position in a dimension, for example to mark an
 * objective or a waypoint.
 *
 * @param xyz       position of the beam base in world coordinates
 * @param dimension dimension the beam belongs to
 * @param color     beam colour
 */
public record BeaconBeamPacket(XYZ xyz, Dimension dimension, RGBColor color) implements Packet {
}
