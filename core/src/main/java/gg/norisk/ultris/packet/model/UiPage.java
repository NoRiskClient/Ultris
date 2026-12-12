package gg.norisk.ultris.packet.model;

import java.util.List;

/**
 * A page of a {@link gg.norisk.ultris.packet.s2c.ScreenPacket}, shown as a tab. The client
 * switches pages on its own and keeps the values the player entered on every page.
 *
 * @param id       page id, used as button target and reported in screen actions
 * @param title    tab label
 * @param elements elements from top to bottom
 */
public record UiPage(String id, String title, List<UiElement> elements) {
}
