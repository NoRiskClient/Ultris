package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.model.Coordinates;
import gg.norisk.ultris.packet.model.Dimension;

import java.awt.Color;

/**
 * Adds a waypoint with its name and distance to the client's waypoint display. Sending it again with the same id replaces it.
 *
 * @param id          waypoint id, used to replace or remove it
 * @param name        waypoint name
 * @param coordinates position in world coordinates
 * @param dimension   dimension the waypoint belongs to
 * @param color       waypoint colour
 */
@NrcPacket
public record WaypointPacket(String id, String name, Coordinates coordinates, Dimension dimension, Color color) implements Packet {
}
