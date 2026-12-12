package gg.norisk.ultris.packet.model;

import java.awt.Color;
import java.util.UUID;

/**
 * A teammate shown by {@link gg.norisk.ultris.packet.s2c.TeamPacket}.
 *
 * @param player   UUID of the teammate
 * @param name     name shown on the marker
 * @param color    marker colour
 * @param location last known position, used while the teammate is out of render distance, may be {@code null}
 */
public record TeamMember(UUID player, String name, Color color, Coordinates location) {
}
