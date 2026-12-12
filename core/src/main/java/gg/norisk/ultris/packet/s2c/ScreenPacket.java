package gg.norisk.ultris.packet.s2c;

import gg.norisk.ultris.packet.Packet;
import gg.norisk.ultris.packet.model.ScreenAnchor;
import gg.norisk.ultris.packet.model.UiAlign;
import gg.norisk.ultris.packet.model.UiElement;
import gg.norisk.ultris.packet.model.UiElementType;
import gg.norisk.ultris.packet.model.UiPage;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Opens a screen rendered by the client itself. Elements are stacked top to bottom and
 * centered, rows put elements side by side. A screen with pages shows them as tabs that the
 * client switches on its own. Sending a screen with the id of an open screen replaces it.
 * Clicks and closing arrive as {@link gg.norisk.ultris.packet.c2s.ScreenActionPacket}. Build
 * one with {@link #builder(String)}.
 *
 * @param id       screen id, echoed in every action
 * @param title    title above the elements
 * @param elements elements of a screen without pages
 * @param pages    pages shown as tabs, the first one opens first, empty for a single page screen
 * @param width    dialog width in GUI pixels, {@code 0} for the default, shrunk to fit the window
 * @param anchor   where the dialog sits in the window, {@code null} for {@link ScreenAnchor#CENTER}
 * @param gap      space between elements in GUI pixels, {@code 0} for the default
 */
@NrcPacket
public record ScreenPacket(String id, String title, List<UiElement> elements, List<UiPage> pages, int width, ScreenAnchor anchor, int gap) implements Packet {

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public abstract static class Elements<B extends Elements<B>> {
        private final Set<String> ids;
        private final List<UiElement> elements = new ArrayList<>();

        private Elements(Set<String> ids) {
            this.ids = ids;
        }

        protected abstract B self();

        protected List<UiElement> elements() {
            return elements;
        }

        public B text(String text) {
            return add(UiElement.of(UiElementType.TEXT, null, text));
        }

        public B text(String text, Color color) {
            return add(UiElement.of(UiElementType.TEXT, null, text).withColor(color));
        }

        public B button(String id, String label) {
            return add(UiElement.of(UiElementType.BUTTON, Objects.requireNonNull(id, "id"), label));
        }

        public B button(String id, String label, String tooltip) {
            return add(UiElement.of(UiElementType.BUTTON, Objects.requireNonNull(id, "id"), label).withTooltip(tooltip));
        }

        public B navigate(String label, String page) {
            return add(UiElement.of(UiElementType.BUTTON, null, label).withTarget(Objects.requireNonNull(page, "page")));
        }

        public B input(String id, String placeholder, int maxLength) {
            return input(id, placeholder, maxLength, "");
        }

        public B input(String id, String placeholder, int maxLength, String value) {
            return add(UiElement.of(UiElementType.INPUT, Objects.requireNonNull(id, "id"), placeholder).withMaxLength(maxLength).withValue(value));
        }

        public B checkbox(String id, String label, boolean checked) {
            return add(UiElement.of(UiElementType.CHECKBOX, Objects.requireNonNull(id, "id"), label).withValue(Boolean.toString(checked)));
        }

        public B slider(String id, String label, double min, double max, double step, double value) {
            if (min >= max) {
                throw new IllegalArgumentException("Slider min must be below max");
            }
            return add(UiElement.of(UiElementType.SLIDER, Objects.requireNonNull(id, "id"), label)
                    .withRange(min, max, step)
                    .withValue(Double.toString(Math.max(min, Math.min(max, value)))));
        }

        public B dropdown(String id, List<String> options, String selected) {
            if (options.isEmpty() || !options.contains(selected)) {
                throw new IllegalArgumentException("Dropdown needs options that contain the selected one");
            }
            return add(UiElement.of(UiElementType.DROPDOWN, Objects.requireNonNull(id, "id"), null).withOptions(options).withValue(selected));
        }

        public B image(String url, int width, int height) {
            if (!Objects.requireNonNull(url, "url").startsWith("https://")) {
                throw new IllegalArgumentException("Image URLs must use https: " + url);
            }
            return add(UiElement.of(UiElementType.IMAGE, null, url).withSize(width, height));
        }

        public B item(String itemId) {
            return add(UiElement.of(UiElementType.ITEM, null, Objects.requireNonNull(itemId, "itemId")));
        }

        public B item(String itemId, String tooltip) {
            return add(UiElement.of(UiElementType.ITEM, null, Objects.requireNonNull(itemId, "itemId")).withTooltip(tooltip));
        }

        public B progress(double fraction, String label) {
            return add(UiElement.of(UiElementType.PROGRESS, null, label).withValue(Double.toString(Math.max(0, Math.min(1, fraction)))));
        }

        public B progress(double fraction, String label, Color color) {
            return add(UiElement.of(UiElementType.PROGRESS, null, label).withColor(color).withValue(Double.toString(Math.max(0, Math.min(1, fraction)))));
        }

        public B divider() {
            return add(UiElement.of(UiElementType.DIVIDER, null, null));
        }

        public B divider(String label) {
            return add(UiElement.of(UiElementType.DIVIDER, null, label));
        }

        public B spacer(int height) {
            return add(UiElement.of(UiElementType.SPACER, null, null).withSize(0, height));
        }

        public B row(Consumer<Row> content) {
            return row(UiAlign.CENTER, 0, content);
        }

        public B row(UiAlign align, int gap, Consumer<Row> content) {
            Row row = new Row(ids);
            content.accept(row);
            return add(UiElement.of(UiElementType.ROW, null, null).withChildren(row.elements()).withAlign(align).withGap(gap));
        }

        public B align(UiAlign align) {
            return replaceLast(last().withAlign(align));
        }

        public B fixedWidth(int width) {
            UiElement last = last();
            return replaceLast(last.withSize(width, last.height()));
        }

        public B tooltip(String tooltip) {
            return replaceLast(last().withTooltip(tooltip));
        }

        private UiElement last() {
            if (elements.isEmpty()) {
                throw new IllegalStateException("Add an element before changing it");
            }
            return elements.get(elements.size() - 1);
        }

        private B replaceLast(UiElement element) {
            elements.set(elements.size() - 1, element);
            return self();
        }

        public B add(UiElement element) {
            if (element.id() != null && !ids.add(element.id())) {
                throw new IllegalArgumentException("Duplicate element id '" + element.id() + "'");
            }
            elements.add(element);
            return self();
        }
    }

    public static final class Row extends Elements<Row> {
        private Row(Set<String> ids) {
            super(ids);
        }

        @Override
        protected Row self() {
            return this;
        }
    }

    public static final class Page extends Elements<Page> {
        private Page(Set<String> ids) {
            super(ids);
        }

        @Override
        protected Page self() {
            return this;
        }
    }

    public static final class Builder extends Elements<Builder> {
        private final String id;
        private final Set<String> ids;
        private final List<UiPage> pages = new ArrayList<>();
        private String title = "";
        private int width;
        private ScreenAnchor anchor = ScreenAnchor.CENTER;
        private int gap;

        private Builder(String id) {
            this(id, new HashSet<>());
        }

        private Builder(String id, Set<String> ids) {
            super(ids);
            this.id = Objects.requireNonNull(id, "id");
            this.ids = ids;
        }

        @Override
        protected Builder self() {
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder width(int width) {
            this.width = width;
            return this;
        }

        public Builder anchor(ScreenAnchor anchor) {
            this.anchor = Objects.requireNonNull(anchor, "anchor");
            return this;
        }

        public Builder gap(int gap) {
            this.gap = gap;
            return this;
        }

        public Builder page(String id, String title, Consumer<Page> content) {
            Objects.requireNonNull(id, "id");
            if (pages.stream().anyMatch(page -> page.id().equals(id))) {
                throw new IllegalArgumentException("Duplicate page id '" + id + "'");
            }
            Page page = new Page(ids);
            content.accept(page);
            pages.add(new UiPage(id, title, List.copyOf(page.elements())));
            return this;
        }

        public ScreenPacket build() {
            if (!pages.isEmpty() && !elements().isEmpty()) {
                throw new IllegalStateException("Put every element on a page once the screen has pages");
            }
            Set<String> pageIds = new HashSet<>();
            pages.forEach(page -> pageIds.add(page.id()));
            List<UiElement> all = new ArrayList<>(elements());
            pages.forEach(page -> all.addAll(page.elements()));
            checkTargets(all, pageIds);
            return new ScreenPacket(id, title, List.copyOf(elements()), List.copyOf(pages), width, anchor, gap);
        }

        private static void checkTargets(List<UiElement> elements, Set<String> pageIds) {
            for (UiElement element : elements) {
                if (element.target() != null && !pageIds.contains(element.target())) {
                    throw new IllegalStateException("Button '" + element.text() + "' points to the unknown page '" + element.target() + "'");
                }
                checkTargets(element.children(), pageIds);
            }
        }
    }
}
