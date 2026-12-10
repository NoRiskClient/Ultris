package gg.norisk.ultris.packet.c2s;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.model.InstalledMod;
import gg.norisk.ultris.packet.s2c.NrcPacket;

import java.util.List;

/**
 * Every mod the client has loaded. The client sends it on its own right after the
 * {@link HandshakeResponsePacket} and again whenever the list changes. The latest list is kept
 * on {@link gg.norisk.ultris.NrcPlayer#mods()}.
 *
 * @param mods loaded mods, {@link gg.norisk.ultris.packet.model.ModType#INTERNAL} for mods
 *             bundled with the NoRisk Client, {@link gg.norisk.ultris.packet.model.ModType#EXTERNAL}
 *             for mods the player added
 */
@NrcPacket
public record InstalledModsPacket(List<InstalledMod> mods) implements Packet {
}
