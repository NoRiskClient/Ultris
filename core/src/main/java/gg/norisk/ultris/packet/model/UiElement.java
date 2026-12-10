package gg.norisk.ultris.packet.model;

import java.awt.Color;

public record UiElement(String id, UiElementType type, String text, Color color, int maxLength) {
}
