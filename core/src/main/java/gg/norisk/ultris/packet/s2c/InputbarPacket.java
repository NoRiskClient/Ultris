package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Opens a single line text prompt on the client. Send it through
 * {@link gg.norisk.ultris.NrcPlayer#request(gg.norisk.ultris.packet.Packet, Class)} to
 * receive the {@link gg.norisk.ultris.packet.c2s.InputbarResponsePacket} as the reply.
 *
 * @param header      prompt title
 * @param placeholder grey hint text shown while the field is empty
 * @param maxLength   maximum number of characters the player may enter
 */
@NrcPacket
public record InputbarPacket(String header, String placeholder, int maxLength) implements Packet {
}
