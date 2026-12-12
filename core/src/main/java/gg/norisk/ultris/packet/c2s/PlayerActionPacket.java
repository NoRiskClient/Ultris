package gg.norisk.ultris.packet.c2s;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.model.Coordinates;
import gg.norisk.ultris.packet.model.PlayerAction;
import gg.norisk.ultris.packet.s2c.NrcPacket;

import java.util.UUID;

/**
 * Reported by the client after the server enabled it with {@link gg.norisk.ultris.packet.s2c.PacketEnrichmentPacket}. Every report carries the player's state at that moment.
 *
 * @param action    what the player did
 * @param target    UUID of the attacked entity for {@link PlayerAction#ATTACK}, otherwise {@code null}
 * @param reach     distance from the eyes to the hit point for {@link PlayerAction#ATTACK}, otherwise {@code 0}
 * @param position  player position
 * @param yaw       head yaw in degrees
 * @param pitch     head pitch in degrees
 * @param sneaking  whether the player sneaks
 * @param sprinting whether the player sprints
 */
@NrcPacket
public record PlayerActionPacket(PlayerAction action, UUID target, double reach, Coordinates position, float yaw, float pitch, boolean sneaking, boolean sprinting) implements Packet {
}
