package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

/**
 * Adds an entry to the client's action wheel. Clicking the entry runs {@code command}
 * as if the player had typed it in chat.
 *
 * @param name    label shown on the wheel
 * @param command command to execute, including the leading slash, e.g. {@code "/spawn"}
 */
@NrcPacket
public record WheelPacket(String name, String command) implements Packet {
}
