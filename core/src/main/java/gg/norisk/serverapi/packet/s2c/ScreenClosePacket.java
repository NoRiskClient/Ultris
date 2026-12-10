package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

/**
 * Closes a screen opened with {@link ScreenPacket}. Ignored if that screen is not open.
 *
 * @param id id of the screen to close
 */
@NrcPacket
public record ScreenClosePacket(String id) implements Packet {
}
