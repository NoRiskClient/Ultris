package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;

import java.util.UUID;

/**
 * Starts or stops a NoRisk emote on an NPC. The NPC entity must be loaded on the client when
 * the packet arrives.
 *
 * @param npc     UUID of the NPC player entity
 * @param emote   emote asset id, e.g. {@code "cow"}
 * @param playing {@code true} to start the emote, {@code false} to stop it
 */
@NrcPacket
public record NpcEmotePacket(UUID npc, String emote, boolean playing) implements Packet {
}
