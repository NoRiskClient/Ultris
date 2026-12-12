package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Shows a cooldown on the HUD. Sending it again with the same id restarts it.
 *
 * @param id             cooldown id, used to restart or remove it
 * @param name           text next to the timer
 * @param durationMillis how long the cooldown runs
 * @param icon           item id shown as icon, e.g. {@code "minecraft:ender_pearl"}, may be {@code null}
 */
@NrcPacket
public record CooldownPacket(String id, String name, long durationMillis, String icon) implements Packet {
}
