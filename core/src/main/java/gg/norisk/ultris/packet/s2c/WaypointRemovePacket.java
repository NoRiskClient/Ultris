package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes a waypoint added by {@link WaypointPacket}.
 *
 * @param id waypoint id
 */
@NrcPacket
public record WaypointRemovePacket(String id) implements Packet {
}
