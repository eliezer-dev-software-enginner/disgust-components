package disgust.icons;

import megalodonte.base.components.Component;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

/**
 * Reusable icon definition. Each call must create a fresh component for its owner, because a JavaFX
 * node can only have one parent: sharing one component between two buttons would move it from the
 * first to the second. Being a functional interface, any {@code (size, color) -> component} lambda is
 * an icon, which is how custom glyphs are passed where a {@link Feather} constant is expected.
 */
@FunctionalInterface
public interface Icon {
    /**
     * Creates a new component that draws this icon.
     * @param size icon size in pixels
     * @param color fill of the glyph
     * @return a new component, not shared with any other caller
     */
    Component create(double size, Paint color);

    /**
     * Creates the icon at the common default of 24px in black.
     * @return a new component
     */
    default Component create() { return create(24, Color.BLACK); }

    /**
     * Creates the icon with a CSS color such as {@code "#2563eb"} or {@code "red"}.
     * @param size icon size in pixels
     * @param color color understood by {@link Color#web(String)}
     * @return a new component
     * @throws IllegalArgumentException when {@code color} is not a valid web color
     */
    default Component create(double size, String color) {
        return create(size, Color.web(color));
    }
}
