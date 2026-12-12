package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Asks the client for every mod it has loaded. Send it through
 * {@link gg.norisk.ultris.NrcPlayer#mods()} to receive the
 * {@link gg.norisk.ultris.packet.c2s.InstalledModsResponsePacket} as the reply.
 */
@NrcPacket
public record InstalledModsPacket() implements Packet {
}
