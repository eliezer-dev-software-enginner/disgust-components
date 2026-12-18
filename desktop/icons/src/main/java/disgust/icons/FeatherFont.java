package disgust.icons;

import javafx.scene.text.Font;
import java.io.IOException;
import java.io.InputStream;

/**
 * Loads the Feather icon font bundled as the {@code feather.ttf} resource of this package, once,
 * when the class is first used. Registering it with JavaFX makes its family available, so glyphs
 * can then be drawn at any size through {@link #at(double)}. A missing or unreadable font is a
 * packaging error: class initialization fails with an {@link ExceptionInInitializerError} caused by
 * an {@link IllegalStateException}.
 */
final class FeatherFont {
    /**
     * Font registered at load time; only its family name is reused.
     */
    private static final Font FONT = load();

    /**
     * Reads and registers the bundled font.
     * @return the font loaded at 24px
     * @throws IllegalStateException when the resource is missing, cannot be read or is not a valid font
     */
    private static Font load() {
        try (InputStream stream = FeatherFont.class.getResourceAsStream("feather.ttf")) {
            if (stream == null) throw new IllegalStateException("Missing bundled Feather font");
            Font font = Font.loadFont(stream, 24);
            if (font == null) throw new IllegalStateException("Unable to load bundled Feather font");
            return font;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read bundled Feather font", e);
        }
    }

    /**
     * Returns the Feather font at the requested size.
     * @param size font size in points, which equals the glyph size of the icon
     * @return the font
     */
    static Font at(double size) { return Font.font(FONT.getFamily(), size); }
}
