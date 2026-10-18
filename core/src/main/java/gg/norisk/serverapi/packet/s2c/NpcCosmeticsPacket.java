package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

import java.util.List;
import java.util.UUID;

/**
 * Dresses an NPC in NoRisk cosmetics. The NPC is any player entity the client can see, for
 * example a Citizens or FancyNpcs fake player. The list replaces the NPC's whole outfit, an
 * empty list removes every cosmetic. Outfits are dropped when the player leaves the server.
 *
 * @param npc       UUID of the NPC player entity
 * @param cosmetics cosmetic ids from the NoRisk shop catalog
 */
@NrcPacket
public record NpcCosmeticsPacket(UUID npc, List<UUID> cosmetics) implements Packet {
}
