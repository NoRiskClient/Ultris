package gg.norisk.ultris.packet.model;

import java.awt.Color;

/**
 * One element of a {@link gg.norisk.ultris.packet.s2c.ScreenPacket}.
 *
 * @param id        element id, echoed in screen actions, {@code null} for text and images
 * @param type      what the element is
 * @param text      text, button label, input placeholder, or for {@link UiElementType#IMAGE} the https URL of a WebP image
 * @param color     text colour, {@code null} for the default
 * @param maxLength maximum input length for {@link UiElementType#INPUT}
 * @param width     image width in GUI pixels for {@link UiElementType#IMAGE}
 * @param height    image height in GUI pixels for {@link UiElementType#IMAGE}
 */
public record UiElement(String id, UiElementType type, String text, Color color, int maxLength, int width, int height) {
}
