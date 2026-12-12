package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.model.Coordinates;
import gg.norisk.ultris.packet.model.Dimension;

/**
 * Removes the marker added by {@link MarkerPacket} at this block.
 *
 * @param coordinates position of the marker, rounded down to the block
 * @param dimension   dimension of the marker
 */
@NrcPacket
public record MarkerRemovePacket(Coordinates coordinates, Dimension dimension) implements Packet {
}
