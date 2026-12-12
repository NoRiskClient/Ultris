package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;

/**
 * Removes every glow added by {@link GlowPacket}.
 */
@NrcPacket
public record GlowResetPacket() implements Packet {
}
