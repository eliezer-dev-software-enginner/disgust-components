package disgust.io;

import disgust.icons.Icon;
import java.util.Objects;
import megalodonte.common_platform.ButtonSize;
import megalodonte.common_platform.ButtonStyle;
import megalodonte.common_platform.ButtonVariant;
import megalodonte.components.Button;
import megalodonte.props.ButtonProps;

/**
 * Disgust button factories backed by Megalodonte's native Android renderer.
 * <p>Three styles are offered: {@code ContainedButton} (filled background), {@code OutlinedButton}
 * (border only) and {@code TextButton} (no background or border). Each style has three
 * overloads: one taking {@link Props} for full control, one with variant and action, and one that
 * also chooses full width. All of them, and {@link #IconButton}, end in the private
 * {@code button(String, Props)} builder, so the defaults are the same everywhere: variant
 * {@code PRIMARY}, size {@code MEDIUM}, natural width, colors and radius from the theme.</p>
 */
public final class ButtonsPack {
    /** Static factory; not instantiable. */
    private ButtonsPack() { }

    /**
     * Mutable, chainable options for the button factories. Defaults: variant {@code PRIMARY}, style
     * {@code FILLED}, size {@code MEDIUM}, natural width, no icon. An {@code onClick} action is
     * required, and at most one of {@code iconStart} and {@code iconEnd} may be set; both are
     * checked when the button is built. Setters reject {@code null}.
     */
    public static final class Props {
        private ButtonVariant variant = ButtonVariant.PRIMARY;
        private ButtonStyle style = ButtonStyle.FILLED;
        private ButtonSize size = ButtonSize.MEDIUM;
        private boolean fillWidth;
        private Icon iconStart;
        private Icon iconEnd;
        private Runnable onClick;

        /** Sets the semantic variant, which picks the theme accent color (e.g. primary, danger);
         * {@code DISABLED} renders a disabled button.
         * @param value variant to use
         * @return these props, for chaining
         * @throws NullPointerException when {@code value} is null
         */
        public Props variant(ButtonVariant value) { variant = Objects.requireNonNull(value); return this; }
        /** Sets the visual style. The style factories ({@code ContainedButton}, {@code OutlinedButton},
         * {@code TextButton}) overwrite it, so it only matters to callers building props for later use.
         * @param value style to use
         * @return these props, for chaining
         * @throws NullPointerException when {@code value} is null
         */
        public Props style(ButtonStyle value) { style = Objects.requireNonNull(value); return this; }
        /** Sets the size preset, which defines font size and padding (font 13, 14 or 16 for small,
         * medium or large).
         * @param value size to use
         * @return these props, for chaining
         * @throws NullPointerException when {@code value} is null
         */
        public Props size(ButtonSize value) { size = Objects.requireNonNull(value); return this; }
        /** Shortcut for {@code style(ButtonStyle.FILLED)}: solid background in the variant color.
         * @return these props, for chaining
         */
        public Props filled() { return style(ButtonStyle.FILLED); }
        /** Shortcut for {@code style(ButtonStyle.OUTLINED)}: border and label in the variant color.
         * @return these props, for chaining
         */
        public Props outlined() { return style(ButtonStyle.OUTLINED); }
        /** Shortcut for {@code style(ButtonStyle.TEXT)}: only the label, in the variant color.
         * @return these props, for chaining
         */
        public Props text() { return style(ButtonStyle.TEXT); }
        /** Shortcut for {@code size(ButtonSize.SMALL)}.
         * @return these props, for chaining
         */
        public Props small() { return size(ButtonSize.SMALL); }
        /** Shortcut for {@code size(ButtonSize.MEDIUM)}, the default.
         * @return these props, for chaining
         */
        public Props medium() { return size(ButtonSize.MEDIUM); }
        /** Shortcut for {@code size(ButtonSize.LARGE)}.
         * @return these props, for chaining
         */
        public Props large() { return size(ButtonSize.LARGE); }
        /** Makes the button take the full width of its parent; the label and icon stay centered.
         * There is no way to turn it off again on the same props.
         * @return these props, for chaining
         */
        public Props fillWidth() { fillWidth = true; return this; }
        /** Shows an 18dp icon before the label, tinted with the label color.
         * @param value icon factory
         * @return these props, for chaining
         * @throws NullPointerException when {@code value} is null
         */
        public Props iconStart(Icon value) { iconStart = Objects.requireNonNull(value); return this; }
        /** Shows an 18dp icon after the label, tinted with the label color.
         * @param value icon factory
         * @return these props, for chaining
         * @throws NullPointerException when {@code value} is null
         */
        public Props iconEnd(Icon value) { iconEnd = Objects.requireNonNull(value); return this; }
        /** Sets the click action, run on the Android main thread.
         * @param value action to run
         * @return these props, for chaining
         * @throws NullPointerException when {@code value} is null
         */
        public Props onClick(Runnable value) { onClick = Objects.requireNonNull(value); return this; }
    }

    /** Builds the native button shared by every factory: copies variant, style, size, full width
     * and icon side into {@link ButtonProps}, attaches the action and creates the icon at 18dp.
     * @param text  label; empty for icon-only buttons
     * @param props Disgust options
     * @return the configured native button
     * @throws NullPointerException  when {@code text} or {@code props} is null
     * @throws IllegalStateException when no {@code onClick} was set, or both icons were set
     */
    private static Button button(String text, Props props) {
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(props, "props");
        if (props.onClick == null) throw new IllegalStateException("Defina onClick(...) em Props");
        if (props.iconStart != null && props.iconEnd != null) {
            throw new IllegalStateException("Use apenas um entre iconStart e iconEnd");
        }

        var nativeProps = new ButtonProps()
                .variant(props.variant)
                .style(props.style)
                .size(props.size);
        if (props.fillWidth) nativeProps.fillWidth();
        if (props.iconEnd != null) nativeProps.iconOnRight();
        var result = new Button(text, nativeProps).onClick(props.onClick);
        Icon icon = props.iconStart != null ? props.iconStart : props.iconEnd;
        if (icon != null) result.icon(icon.create(18));
        return result;
    }

    /** Creates a filled button from caller props. Note that the style of {@code props} itself is
     * changed to {@code FILLED}.
     * @param text  label
     * @param props options; must contain {@code onClick}
     * @return a filled native button
     * @throws NullPointerException  when an argument is null
     * @throws IllegalStateException when {@code props} has no action or two icons
     */
    public static Button ContainedButton(String text, Props props) {
        return button(text, props.filled());
    }

    /** Creates a filled button with natural width and medium size.
     * @param text    label
     * @param variant semantic variant that picks the color
     * @param onClick action run when the button is tapped
     * @return a filled native button
     * @throws NullPointerException when an argument is null
     */
    public static Button ContainedButton(String text, ButtonVariant variant, Runnable onClick) {
        return button(text, new Props().variant(variant).filled().onClick(onClick));
    }

    /** Creates a filled button, optionally as wide as its parent (typical for a form's main action).
     * @param text      label
     * @param variant   semantic variant that picks the color
     * @param fillWidth whether the button takes the full parent width
     * @param onClick   action run when the button is tapped
     * @return a filled native button
     * @throws NullPointerException when an argument is null
     */
    public static Button ContainedButton(String text, ButtonVariant variant, boolean fillWidth, Runnable onClick) {
        var props = new Props().variant(variant).filled().onClick(onClick);
        if (fillWidth) props.fillWidth();
        return button(text, props);
    }

    /** Creates an outlined button from caller props. Note that the style of {@code props} itself is
     * changed to {@code OUTLINED}.
     * @param text  label
     * @param props options; must contain {@code onClick}
     * @return an outlined native button
     * @throws NullPointerException  when an argument is null
     * @throws IllegalStateException when {@code props} has no action or two icons
     */
    public static Button OutlinedButton(String text, Props props) {
        return button(text, props.outlined());
    }

    /** Creates an outlined button with natural width and medium size.
     * @param text    label
     * @param variant semantic variant that picks the color
     * @param onClick action run when the button is tapped
     * @return an outlined native button
     * @throws NullPointerException when an argument is null
     */
    public static Button OutlinedButton(String text, ButtonVariant variant, Runnable onClick) {
        return button(text, new Props().variant(variant).outlined().onClick(onClick));
    }

    /** Creates an outlined button, optionally as wide as its parent.
     * @param text      label
     * @param variant   semantic variant that picks the color
     * @param fillWidth whether the button takes the full parent width
     * @param onClick   action run when the button is tapped
     * @return an outlined native button
     * @throws NullPointerException when an argument is null
     */
    public static Button OutlinedButton(String text, ButtonVariant variant, boolean fillWidth, Runnable onClick) {
        var props = new Props().variant(variant).outlined().onClick(onClick);
        if (fillWidth) props.fillWidth();
        return button(text, props);
    }

    /** Creates a text-only button from caller props. Note that the style of {@code props} itself is
     * changed to {@code TEXT}.
     * @param text  label
     * @param props options; must contain {@code onClick}
     * @return a text-style native button
     * @throws NullPointerException  when an argument is null
     * @throws IllegalStateException when {@code props} has no action or two icons
     */
    public static Button TextButton(String text, Props props) {
        return button(text, props.text());
    }

    /** Creates a text-only button with natural width and medium size.
     * @param text    label
     * @param variant semantic variant that picks the color
     * @param onClick action run when the button is tapped
     * @return a text-style native button
     * @throws NullPointerException when an argument is null
     */
    public static Button TextButton(String text, ButtonVariant variant, Runnable onClick) {
        return button(text, new Props().variant(variant).text().onClick(onClick));
    }

    /** Creates a text-only button, optionally as wide as its parent.
     * @param text      label
     * @param variant   semantic variant that picks the color
     * @param fillWidth whether the button takes the full parent width
     * @param onClick   action run when the button is tapped
     * @return a text-style native button
     * @throws NullPointerException when an argument is null
     */
    public static Button TextButton(String text, ButtonVariant variant, boolean fillWidth, Runnable onClick) {
        var props = new Props().variant(variant).text().onClick(onClick);
        if (fillWidth) props.fillWidth();
        return button(text, props);
    }

    /** Creates a filled, medium, {@code PRIMARY} button that shows only an 18dp icon. Because it
     * has no visible text, the accessible label is mandatory: screen readers announce it instead.
     * @param icon            icon factory
     * @param accessibleLabel text announced by screen readers
     * @param onClick         action run when the button is tapped
     * @return an icon-only native button
     * @throws IllegalArgumentException when {@code accessibleLabel} is null or blank
     * @throws NullPointerException     when {@code icon} or {@code onClick} is null
     */
    public static Button IconButton(Icon icon, String accessibleLabel, Runnable onClick) {
        if (accessibleLabel == null || accessibleLabel.isBlank()) {
            throw new IllegalArgumentException("accessibleLabel é obrigatório");
        }
        return button("", new Props().iconStart(icon).onClick(onClick))
                .accessibleLabel(accessibleLabel);
    }
}
