package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

/**
 * Overrides the gamemode text the client displays for this server, for example in the
 * Discord rich presence or the HUD.
 *
 * @param gamemode display name such as {@code "Bedwars"} or {@code "Lobby"}
 */
@NrcPacket
public record GamemodePacket(String gamemode) implements Packet {
}
