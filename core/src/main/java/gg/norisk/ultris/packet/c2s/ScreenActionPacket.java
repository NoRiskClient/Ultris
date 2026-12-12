package gg.norisk.ultris.packet.c2s;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.s2c.NrcPacket;

import java.util.Map;

/**
 * Sent when the player clicks a button on a screen opened with
 * {@link gg.norisk.ultris.packet.s2c.ScreenPacket}, or closes that screen. Buttons that only
 * switch pages are handled by the client and send nothing.
 *
 * @param screen  id of the screen
 * @param element id of the clicked button, {@code null} when the screen was closed
 * @param inputs  current value of every input, checkbox, slider and dropdown on every page, keyed by
 *                element id: input text, {@code "true"}/{@code "false"}, the slider number, the selected option
 * @param closed  {@code true} when the player closed the screen
 * @param page    id of the page the player was on, {@code null} for a screen without pages
 */
@NrcPacket
public record ScreenActionPacket(String screen, String element, Map<String, String> inputs, boolean closed, String page) implements Packet {
}
