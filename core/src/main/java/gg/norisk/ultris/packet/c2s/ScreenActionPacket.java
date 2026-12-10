package gg.norisk.ultris.packet.c2s;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.s2c.NrcPacket;

import java.util.Map;

/**
 * Sent when the player clicks a button on a screen opened with
 * {@link gg.norisk.ultris.packet.s2c.ScreenPacket}, or closes that screen.
 *
 * @param screen  id of the screen
 * @param element id of the clicked button, {@code null} when the screen was closed
 * @param inputs  current text of every input element on the screen, keyed by element id
 * @param closed  {@code true} when the player closed the screen
 */
@NrcPacket
public record ScreenActionPacket(String screen, String element, Map<String, String> inputs, boolean closed) implements Packet {
}
