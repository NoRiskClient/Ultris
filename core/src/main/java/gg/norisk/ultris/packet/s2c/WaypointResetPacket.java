package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes every waypoint added by {@link WaypointPacket}.
 */
@NrcPacket
public record WaypointResetPacket() implements Packet {
}
