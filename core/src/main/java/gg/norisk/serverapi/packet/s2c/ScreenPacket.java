package gg.norisk.serverapi.packet.s2c;

import gg.norisk.serverapi.packet.Packet;
import gg.norisk.serverapi.packet.model.UiElement;
import gg.norisk.serverapi.packet.model.UiElementType;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Opens a screen rendered by the client itself. Elements are stacked top to bottom in list
 * order and centered, so the layout fits every GUI scale. Sending a screen with the id of an
 * open screen replaces it. Clicks and closing arrive as
 * {@link gg.norisk.serverapi.packet.c2s.ScreenActionPacket}. Build one with {@link #builder(String)}.
 *
 * @param id       screen id, echoed in every action
 * @param title    title above the elements
 * @param elements elements from top to bottom
 */
@NrcPacket
public record ScreenPacket(String id, String title, List<UiElement> elements) implements Packet {

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private final List<UiElement> elements = new ArrayList<>();
        private String title = "";

        private Builder(String id) {
            this.id = Objects.requireNonNull(id, "id");
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder text(String text) {
            return text(text, null);
        }

        public Builder text(String text, Color color) {
            return add(new UiElement(null, UiElementType.TEXT, text, color, 0));
        }

        public Builder button(String id, String label) {
            return add(new UiElement(Objects.requireNonNull(id, "id"), UiElementType.BUTTON, label, null, 0));
        }

        public Builder input(String id, String placeholder, int maxLength) {
            return add(new UiElement(Objects.requireNonNull(id, "id"), UiElementType.INPUT, placeholder, null, maxLength));
        }

        public Builder add(UiElement element) {
            if (element.id() != null && elements.stream().anyMatch(existing -> element.id().equals(existing.id()))) {
                throw new IllegalArgumentException("Duplicate element id '" + element.id() + "'");
            }
            elements.add(element);
            return this;
        }

        public ScreenPacket build() {
            return new ScreenPacket(id, title, List.copyOf(elements));
        }
    }
}
