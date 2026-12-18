package disgust.io;

import javafx.scene.paint.Color;
import megalodonte.base.Redirect;
import megalodonte.base.async.RunnableThrowing;
import megalodonte.base.components.IconInterface;
import megalodonte.base.components.Props;
import megalodonte.components.Button;
import megalodonte.common_platform.ButtonSize;
import megalodonte.common_platform.ButtonStyle;
import megalodonte.common_platform.ButtonVariant;
import megalodonte.props.ButtonProps;
import disgust.icons.Icon;
import megalodonte.base.components.Component;


import java.util.Objects;

/**
 * Disgust button factories backed by Megalodonte's JavaFX {@link Button}.
 * <p>Three styles are offered: {@code ContainedButton} (filled background), {@code OutlinedButton}
 * (border only) and {@code TextButton} (no background or border). Each style has a {@link Props}
 * overload for full control and shortcut overloads for a link ({@code href}), an action, full width
 * and a leading or trailing icon. Every factory, and {@code IconButton}, ends in the private
 * {@code button(String, Props)} builder, so the rules and defaults are the same everywhere: variant
 * {@code PRIMARY}, natural width, padding 15px horizontal and 10px vertical, colors from the
 * variant and style, and a 14px icon painted in the button text color.</p>
 * <p>Exactly one of {@code href} and {@code onClick} must be set, and at most one of
 * {@code iconStart} and {@code iconEnd}; violations are reported with
 * {@link IllegalStateException} when the button is built.</p>
 */
public final class ButtonsPack {

    /**
     * Static factory; not instantiable.
     */
    private ButtonsPack() {}

    /**
     * Size, in pixels, of the icon drawn next to the label, chosen to match the button font.
     */
    private static final double ICON_SIZE = 14;

    /**
     * Creates an icon-only button from an existing component, such as a custom glyph or an image. The
     * component is used as is (size and color are not applied) and, being a JavaFX node, it can belong
     * to only one button; use the {@link Icon} overload when the same icon appears in several places.
     * @param icon component shown as the button graphic
     * @param accessibleLabel name read by screen readers; required because the button has no text
     * @param onClick action run when the button is activated
     * @return the button
     * @throws NullPointerException when {@code icon} is null
     * @throws IllegalArgumentException when {@code accessibleLabel} is null or blank
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button IconButton(Component icon, String accessibleLabel, RunnableThrowing onClick) {
        Objects.requireNonNull(icon, "icon");
        return IconButton((size, color) -> icon, accessibleLabel, onClick);
    }

    /**
     * Creates an icon-only action with a required accessible name. The icon is drawn at 14px in the
     * button text color and the label text is hidden ({@code GRAPHIC_ONLY}). The click handler is moved
     * from the mouse-click event to the JavaFX action event, so Enter and Space activate the button
     * from the keyboard as well as the mouse; exceptions thrown by the action are sent to
     * {@code ErrorReporter}.
     * @param icon icon definition drawn as the graphic
     * @param accessibleLabel name read by screen readers
     * @param onClick action run when the button is activated
     * @return the button
     * @throws NullPointerException when {@code icon} is null
     * @throws IllegalArgumentException when {@code accessibleLabel} is null or blank
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button IconButton(Icon icon, String accessibleLabel, RunnableThrowing onClick) {
        Objects.requireNonNull(icon, "icon");
        if (accessibleLabel == null || accessibleLabel.isBlank()) {
            throw new IllegalArgumentException("accessibleLabel é obrigatório");
        }
        var button = button("", new Props().iconStart(icon).onClick(onClick));
        var node = (javafx.scene.control.Button) button.getJavaFxNode();
        node.setAccessibleText(accessibleLabel);
        node.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        node.setOnMouseClicked(null);
        node.setOnAction(event -> {
            try { onClick.run(); }
            catch (Exception e) { megalodonte.application.ErrorReporter.handle(e); }
        });
        return button;
    }

    /**
     * Mutable, chainable configuration of a pack button: plain data, nothing is built until it is passed
     * to a factory such as {@link ButtonsPack#ContainedButton(String, Props)}. Defaults: variant
     * {@code PRIMARY}, style {@code FILLED}, size {@code MEDIUM}, natural width, no icon, no action.
     * The style factories overwrite the style. Setters accept null, which clears the option.
     */
    public static class Props {
        /**
         * Semantic color; {@code PRIMARY} unless changed.
         */
        private ButtonVariant variant = ButtonVariant.PRIMARY;
        /**
         * Visual style; overwritten by the style factories.
         */
        private ButtonStyle style = ButtonStyle.FILLED;
        /**
         * Requested size; stored but not applied by the desktop builder.
         */
        private ButtonSize size = ButtonSize.MEDIUM;
        /**
         * Whether the button stretches to the parent width; false by default.
         */
        private boolean fillWidth;
        /**
         * Icon before the label, or null; exclusive with {@code iconEnd}.
         */
        private Icon iconStart;
        /**
         * Icon after the label, or null; exclusive with {@code iconStart}.
         */
        private Icon iconEnd;
        /**
         * Route opened on click, or null; exclusive with {@code onClick}.
         */
        private String href;
        /**
         * Action run on click, or null; exclusive with {@code href}.
         */
        private RunnableThrowing onClick;

        /**
         * Creates props with the defaults listed on the class.
         */
        public Props() {}

        /**
         * Sets the semantic variant, which picks the accent color (e.g. primary, success, danger);
         * {@code DISABLED} renders a disabled button.
         * @param variant variant to use
         * @return these props, for chaining
         */
        public Props variant(ButtonVariant variant) { this.variant = variant; return this; }
        /**
         * Selects the filled style: solid background in the variant color.
         * @return these props, for chaining
         */
        public Props filled() { this.style = ButtonStyle.FILLED; return this; }
        /**
         * Selects the outlined style: transparent background with a border in the variant color.
         * @return these props, for chaining
         */
        public Props outlined() { this.style = ButtonStyle.OUTLINED; return this; }
        /**
         * Selects the text style: no background or border, only the colored label.
         * @return these props, for chaining
         */
        public Props text() { this.style = ButtonStyle.TEXT; return this; }
        /**
         * Sets the size to {@code SMALL}. The desktop builder currently does not pass the size on to the
         * button, so this has no visible effect yet.
         * @return these props, for chaining
         */
        public Props small() { this.size = ButtonSize.SMALL; return this; }
        /**
         * Sets the size to {@code MEDIUM}, the default. Not applied by the desktop builder yet.
         * @return these props, for chaining
         */
        public Props medium() { this.size = ButtonSize.MEDIUM; return this; }
        /**
         * Sets the size to {@code LARGE}. Not applied by the desktop builder yet.
         * @return these props, for chaining
         */
        public Props large() { this.size = ButtonSize.LARGE; return this; }
        /**
         * Sets the size preset. It is stored for API parity with the Android pack but the desktop builder
         * does not use it yet: buttons always get the fixed 15px/10px padding.
         * @param size size to use
         * @return these props, for chaining
         */
        public Props size(ButtonSize size) { this.size = size; return this; }
        /**
         * Makes the button stretch to the width of its parent, as for the main action of a form.
         * @return these props, for chaining
         */
        public Props fillWidth() { this.fillWidth = true; return this; }
        /**
         * Places an icon before the label. Cannot be combined with {@link #iconEnd(Icon)}.
         * @param icon icon definition, drawn at 14px in the button text color
         * @return these props, for chaining
         */
        public Props iconStart(Icon icon) { this.iconStart = icon; return this; }
        /**
         * Places an icon after the label, as in "Avançar →". Cannot be combined with
         * {@link #iconStart(Icon)}.
         * @param icon icon definition, drawn at 14px in the button text color
         * @return these props, for chaining
         */
        public Props iconEnd(Icon icon) { this.iconEnd = icon; return this; }
        /**
         * Places an existing component before the label. A component instance belongs to one button;
         * use {@link Icon} for a reusable factory. The component is shown as is, without the 14px size or
         * the text color.
         * @param icon component used as the leading graphic
         * @return these props, for chaining
         * @throws NullPointerException when {@code icon} is null
         */
        public Props iconStart(Component icon) {
            Objects.requireNonNull(icon, "icon");
            return iconStart((size, color) -> icon);
        }
        /**
         * Places an existing component after the label. As with {@link #iconStart(Component)}, the
         * instance belongs to one button and keeps its own size and color.
         * @param icon component used as the trailing graphic
         * @return these props, for chaining
         * @throws NullPointerException when {@code icon} is null
         */
        public Props iconEnd(Component icon) {
            Objects.requireNonNull(icon, "icon");
            return iconEnd((size, color) -> icon);
        }
        /**
         * Makes the button navigate to a route through {@code Redirect.to} instead of running an action.
         * Cannot be combined with {@link #onClick(RunnableThrowing)}.
         * @param href route to open on click
         * @return these props, for chaining
         */
        public Props href(String href) { this.href = href; return this; }
        /**
         * Sets the action run on click. Cannot be combined with {@link #href(String)}.
         * @param onClick action to run; it may throw
         * @return these props, for chaining
         */
        public Props onClick(RunnableThrowing onClick) { this.onClick = onClick; return this; }
        /**
         * Sets the visual style directly. The style factories ({@code ContainedButton},
         * {@code OutlinedButton}, {@code TextButton}) overwrite it, so it only matters to code that builds
         * props for later use.
         * @param style style to use
         * @return these props, for chaining
         */
        public Props style(ButtonStyle style) {this.style = style; return this; }
    }

    /**
     * Translates pack props into Megalodonte button props: fixed padding (15px left and right, 10px top
     * and bottom), variant, style, full width when requested and the icon on the right when
     * {@code iconEnd} is set. Size and the icon itself are not handled here.
     * @param props pack configuration
     * @return new Megalodonte props
     */
    private static ButtonProps toButtonProps(Props props) {
        var buttonProps = new ButtonProps()
                .paddingLeft(15).paddingRight(15).paddingTop(10).paddingDown(10)
                .variant(props.variant)
                .style(props.style);
        if (props.fillWidth) buttonProps.fillWidth();
        if (props.iconEnd != null) buttonProps.iconOnRight();
        return buttonProps;
    }

    /**
     * Builds the {@link Button} from a configured {@link Props}; every public factory ends here. It
     * validates the props, turns {@code href} into a {@code Redirect.to} action and, after the button
     * exists, adds the icon in the button's text color, which is only resolved once the button is
     * constructed.
     * @param text button label; may be empty for icon-only buttons
     * @param props configuration to apply
     * @return the button
     * @throws NullPointerException when {@code text} or {@code props} is null
     * @throws IllegalStateException when both icons are set, when both or neither of {@code href} and
     * {@code onClick} are set
     */
    private static Button button(String text, Props props) {
        Objects.requireNonNull(text, "text é obrigatório");
        Objects.requireNonNull(props, "props é obrigatório");
        if (props.iconStart != null && props.iconEnd != null) {
            throw new IllegalStateException("Use apenas um entre iconStart e iconEnd, não os dois");
        }
        if (props.href != null && props.onClick != null) {
            throw new IllegalStateException("Use apenas um entre href e onClick, não os dois");
        }
        if (props.href == null && props.onClick == null) {
            throw new IllegalStateException("Defina href(...) ou onClick(...) em Props");
        }

        RunnableThrowing finalOnClick = props.href != null ? () -> Redirect.to(props.href) : props.onClick;

        var buttonProps = toButtonProps(props);
        var btn = new Button(text, buttonProps).onClick(finalOnClick);

        // buttonProps.getTextColor() só reflete o valor correto depois que o Button
        // termina de construir (Props.apply roda dentro do super(...)).
        Icon icon = props.iconStart != null ? props.iconStart : props.iconEnd;
        if (icon != null) {
            btn.icon(IconInterface.of(icon.create(ICON_SIZE, Color.web(buttonProps.getTextColor())).getJavaFxNode()));
        }

        return btn;
    }

    // ---- Atalhos finos, mantidos pra compatibilidade com código existente ----

    /**
     * Builds props from loose arguments for the shortcut factories, kept for compatibility with existing
     * code, and delegates to {@link #button(String, Props)}. Null icons, href or action are left unset.
     * @param text button label
     * @param variant semantic variant
     * @param style visual style
     * @param fillWidth whether the button stretches to the parent width
     * @param iconStart leading icon, or null
     * @param iconEnd trailing icon, or null
     * @param href route to open, or null
     * @param onClick action to run, or null
     * @return the button
     * @throws IllegalStateException when both or neither of {@code href} and {@code onClick} are given
     */
    private static Button buildShortcut(String text, ButtonVariant variant, ButtonStyle style,
                                        boolean fillWidth, Icon iconStart, Icon iconEnd,
                                        String href, RunnableThrowing onClick) {
        var props = new Props().variant(variant).style(style);
        if (fillWidth) props.fillWidth();
        if (iconStart != null) props.iconStart(iconStart);
        if (iconEnd != null) props.iconEnd(iconEnd);
        if (href != null) props.href(href);
        if (onClick != null) props.onClick(onClick);
        return button(text, props);
    }

    // -- Contained --

    /**
     * Creates a filled link button with natural width that navigates to a route on click.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param href route opened through {@code Redirect.to}
     * @return the button
     * @throws IllegalStateException when {@code href} is null
     */
    public static Button ContainedButton(String text, ButtonVariant variant, String href) {
        return buildShortcut(text, variant, ButtonStyle.FILLED, false, null, null, href, null);
    }

    /**
     * Creates a filled button with natural width that runs an action.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button ContainedButton(String text, ButtonVariant variant, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.FILLED, false, null, null, null, onClick);
    }

    /**
     * Creates a filled button that runs an action, optionally stretching to the parent width.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param fillWidth whether the button fills the width of its parent
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button ContainedButton(String text, ButtonVariant variant, boolean fillWidth, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.FILLED, fillWidth, null, null, null, onClick);
    }

    /**
     * Creates a filled button with natural width and a 14px icon before the label.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param icon leading icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button ContainedButtonWithIconStart(String text, ButtonVariant variant, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.FILLED, false, icon, null, null, onClick);
    }

    /**
     * Creates a filled button with a 14px icon before the label, optionally filling the parent width.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param fillWidth whether the button fills the width of its parent
     * @param icon leading icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button ContainedButtonWithIconStart(String text, ButtonVariant variant, boolean fillWidth, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.FILLED, fillWidth, icon, null, null, onClick);
    }

    /**
     * Creates a filled button with natural width and a 14px icon after the label.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param icon trailing icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button ContainedButtonWithIconEnd(String text, ButtonVariant variant, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.FILLED, false, null, icon, null, onClick);
    }

    /**
     * Creates a filled button with a 14px icon after the label, optionally filling the parent width.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param fillWidth whether the button fills the width of its parent
     * @param icon trailing icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button ContainedButtonWithIconEnd(String text, ButtonVariant variant, boolean fillWidth, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.FILLED, fillWidth, null, icon, null, onClick);
    }

    /**
     * Creates a filled button from full props. The props' style is overwritten with {@code FILLED}
     * (the props object itself is modified); variant, width, icon and action are kept.
     * @param text button label
     * @param props configuration; must set exactly one of {@code href} and {@code onClick}
     * @return the button
     * @throws NullPointerException when {@code props} is null
     * @throws IllegalStateException when the props are inconsistent (see the class description)
     */
    public static Button ContainedButton(String text, Props props) {
        return button(text, props.filled());
    }

    // -- Outlined --

    /**
     * Creates a outlined link button with natural width that navigates to a route on click.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param href route opened through {@code Redirect.to}
     * @return the button
     * @throws IllegalStateException when {@code href} is null
     */
    public static Button OutlinedButton(String text, ButtonVariant variant, String href) {
        return buildShortcut(text, variant, ButtonStyle.OUTLINED, false, null, null, href, null);
    }

    /**
     * Creates a outlined button with natural width that runs an action.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button OutlinedButton(String text, ButtonVariant variant, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.OUTLINED, false, null, null, null, onClick);
    }

    /**
     * Creates a outlined button that runs an action, optionally stretching to the parent width.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param fillWidth whether the button fills the width of its parent
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button OutlinedButton(String text, ButtonVariant variant, boolean fillWidth, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.OUTLINED, fillWidth, null, null, null, onClick);
    }

    /**
     * Creates a outlined button with natural width and a 14px icon before the label.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param icon leading icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button OutlinedButtonWithIconStart(String text, ButtonVariant variant, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.OUTLINED, false, icon, null, null, onClick);
    }

    /**
     * Creates a outlined button with a 14px icon before the label, optionally filling the parent width.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param fillWidth whether the button fills the width of its parent
     * @param icon leading icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button OutlinedButtonWithIconStart(String text, ButtonVariant variant, boolean fillWidth, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.OUTLINED, fillWidth, icon, null, null, onClick);
    }

    /**
     * Creates a outlined button with natural width and a 14px icon after the label.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param icon trailing icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button OutlinedButtonWithIconEnd(String text, ButtonVariant variant, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.OUTLINED, false, null, icon, null, onClick);
    }

    /**
     * Creates a outlined button with a 14px icon after the label, optionally filling the parent width.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param fillWidth whether the button fills the width of its parent
     * @param icon trailing icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button OutlinedButtonWithIconEnd(String text, ButtonVariant variant, boolean fillWidth, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.OUTLINED, fillWidth, null, icon, null, onClick);
    }

    /**
     * Creates a outlined button from full props. The props' style is overwritten with {@code OUTLINED}
     * (the props object itself is modified); variant, width, icon and action are kept.
     * @param text button label
     * @param props configuration; must set exactly one of {@code href} and {@code onClick}
     * @return the button
     * @throws NullPointerException when {@code props} is null
     * @throws IllegalStateException when the props are inconsistent (see the class description)
     */
    public static Button OutlinedButton(String text, Props props) {
        return button(text, props.outlined());
    }

    // -- Text --

    /**
     * Creates a text-only link button with natural width that navigates to a route on click.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param href route opened through {@code Redirect.to}
     * @return the button
     * @throws IllegalStateException when {@code href} is null
     */
    public static Button TextButton(String text, ButtonVariant variant, String href) {
        return buildShortcut(text, variant, ButtonStyle.TEXT, false, null, null, href, null);
    }

    /**
     * Creates a text-only button with natural width that runs an action.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button TextButton(String text, ButtonVariant variant, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.TEXT, false, null, null, null, onClick);
    }

    /**
     * Creates a text-only button that runs an action, optionally stretching to the parent width.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param fillWidth whether the button fills the width of its parent
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button TextButton(String text, ButtonVariant variant, boolean fillWidth, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.TEXT, fillWidth, null, null, null, onClick);
    }

    /**
     * Creates a text-only button with natural width and a 14px icon before the label.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param icon leading icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button TextButtonWithIconStart(String text, ButtonVariant variant, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.TEXT, false, icon, null, null, onClick);
    }

    /**
     * Creates a text-only button with a 14px icon before the label, optionally filling the parent width.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param fillWidth whether the button fills the width of its parent
     * @param icon leading icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button TextButtonWithIconStart(String text, ButtonVariant variant, boolean fillWidth, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.TEXT, fillWidth, icon, null, null, onClick);
    }

    /**
     * Creates a text-only button with natural width and a 14px icon after the label.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param icon trailing icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button TextButtonWithIconEnd(String text, ButtonVariant variant, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.TEXT, false, null, icon, null, onClick);
    }

    /**
     * Creates a text-only button with a 14px icon after the label, optionally filling the parent width.
     * @param text button label
     * @param variant semantic variant that picks the color
     * @param fillWidth whether the button fills the width of its parent
     * @param icon trailing icon, painted in the text color; null omits it
     * @param onClick action run on click
     * @return the button
     * @throws IllegalStateException when {@code onClick} is null
     */
    public static Button TextButtonWithIconEnd(String text, ButtonVariant variant, boolean fillWidth, Icon icon, RunnableThrowing onClick) {
        return buildShortcut(text, variant, ButtonStyle.TEXT, fillWidth, null, icon, null, onClick);
    }

    /**
     * Creates a text-only button from full props. The props' style is overwritten with {@code TEXT}
     * (the props object itself is modified); variant, width, icon and action are kept.
     * @param text button label
     * @param props configuration; must set exactly one of {@code href} and {@code onClick}
     * @return the button
     * @throws NullPointerException when {@code props} is null
     * @throws IllegalStateException when the props are inconsistent (see the class description)
     */
    public static Button TextButton(String text, Props props) {
        return button(text, props.text());
    }

}
