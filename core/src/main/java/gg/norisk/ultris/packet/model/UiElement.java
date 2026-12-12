package gg.norisk.ultris.packet.model;

import java.awt.Color;
import java.util.List;

/**
 * One element of a {@link gg.norisk.ultris.packet.s2c.ScreenPacket}. Build them with
 * {@link gg.norisk.ultris.packet.s2c.ScreenPacket#builder(String)} rather than by hand.
 *
 * @param id        element id, echoed in screen actions and used as key in their inputs,
 *                  {@code null} for elements the player cannot interact with
 * @param type      what the element is
 * @param text      text, button or checkbox label, input placeholder, slider label, divider label,
 *                  item id for {@link UiElementType#ITEM}, https WebP URL for {@link UiElementType#IMAGE}
 * @param color     text colour, {@code null} for the default
 * @param maxLength maximum input length for {@link UiElementType#INPUT}
 * @param width     width in GUI pixels for images and progress bars, {@code 0} for the full width
 * @param height    height in GUI pixels for images and spacers
 * @param value     initial value: input text, {@code "true"}/{@code "false"} for checkboxes,
 *                  a number for sliders, the selected option for dropdowns, {@code 0..1} for progress bars
 * @param options   choices of a {@link UiElementType#DROPDOWN}
 * @param min       lowest slider value
 * @param max       highest slider value
 * @param step      slider step, {@code 0} for continuous
 * @param target    page id a {@link UiElementType#BUTTON} switches to on the client instead of sending an action
 * @param tooltip   text shown while hovering, {@code null} for none
 * @param children  elements placed side by side in a {@link UiElementType#ROW}
 * @param align     horizontal position of the element, {@code null} for {@link UiAlign#CENTER}
 * @param gap       space between the elements of a {@link UiElementType#ROW} in GUI pixels, {@code 0} for the default
 */
public record UiElement(
        String id,
        UiElementType type,
        String text,
        Color color,
        int maxLength,
        int width,
        int height,
        String value,
        List<String> options,
        double min,
        double max,
        double step,
        String target,
        String tooltip,
        List<UiElement> children,
        UiAlign align,
        int gap
) {
    public static UiElement of(UiElementType type, String id, String text) {
        return new UiElement(id, type, text, null, 0, 0, 0, null, List.of(), 0, 0, 0, null, null, List.of(), null, 0);
    }

    public UiElement withColor(Color color) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withMaxLength(int maxLength) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withSize(int width, int height) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withValue(String value) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withOptions(List<String> options) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, List.copyOf(options), min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withRange(double min, double max, double step) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withTarget(String target) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withTooltip(String tooltip) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withAlign(UiAlign align) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withGap(int gap) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, children, align, gap);
    }

    public UiElement withChildren(List<UiElement> children) {
        return new UiElement(id, type, text, color, maxLength, width, height, value, options, min, max, step, target, tooltip, List.copyOf(children), align, gap);
    }
}
