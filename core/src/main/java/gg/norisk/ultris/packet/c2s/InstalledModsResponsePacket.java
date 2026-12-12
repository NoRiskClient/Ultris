package gg.norisk.ultris.packet.c2s;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.model.InstalledMod;
import gg.norisk.ultris.packet.s2c.NrcPacket;

import java.util.List;

/**
 * The client's answer to {@link gg.norisk.ultris.packet.s2c.InstalledModsPacket}, carrying the
 * request id of that packet.
 *
 * @param mods loaded mods, {@link gg.norisk.ultris.packet.model.ModType#INTERNAL} for mods
 *             bundled with the NoRisk Client, {@link gg.norisk.ultris.packet.model.ModType#EXTERNAL}
 *             for mods the player added
 */
@NrcPacket
public record InstalledModsResponsePacket(List<InstalledMod> mods) implements Packet {
}
