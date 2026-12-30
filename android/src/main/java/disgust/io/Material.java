package disgust.io;

import disgust.icons.Icon;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeColors;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Card;
import megalodonte.components.Modal;
import megalodonte.components.ProgressBar;
import megalodonte.components.SpacerVertical;
import megalodonte.components.Switch;
import megalodonte.components.Text;
import megalodonte.components.Button;
import megalodonte.components.layout_components.Column;
import megalodonte.components.layout_components.Row;
import megalodonte.components.layout_components.Stack;
import megalodonte.props.CardProps;
import megalodonte.props.ColumnProps;
import megalodonte.props.RowProps;
import megalodonte.props.TextProps;
import megalodonte.Show;

import java.util.List;
import java.util.Objects;

/**
 * Material-style compositions for Android, built entirely from native Megalodonte components, with
 * the same names and parameters as the desktop class.
 * <p>Colors come from the active Megalodonte theme (primary, success, warning, danger, surface and
 * text colors) and are read when each component is created, so the theme must be configured
 * first. Factories validate their text arguments and throw {@link IllegalArgumentException} for
 * blank labels, so an empty status never reaches the screen.</p>
 * <p>Factories that show text also accept a {@link ReadableState}: the component follows the state
 * without being rebuilt by the caller. In those overloads only the value at creation is validated;
 * keep later values non-null and non-blank.</p>
 * <p>The desktop {@code accordion}, {@code tabs}, {@code slider} and
 * {@code radioGroup} are not here: Megalodonte Android has no component for them yet.</p>
 */
public final class Material {
    /** Importance of a message; it selects the accent color. */
    public enum Severity {
        /** Neutral information, in the theme primary color. */
        INFO,
        /** Something worked, in the theme success color. */
        SUCCESS,
        /** Something needs attention, in the theme warning color. */
        WARNING,
        /** Something failed, in the theme danger color. */
        ERROR
    }

    /**
     * Static factory; not instantiable.
     */
    private Material() {}

    /**
     * Reads the palette of the current theme.
     * @return the theme colors
     * @throws NullPointerException when no Megalodonte theme has been configured
     */
    private static ThemeColors colors() {
        return Objects.requireNonNull(ThemeManager.theme(), "Configure the Megalodonte theme first").colors();
    }

    /**
     * Maps a severity to its theme color (see {@link Severity}).
     * @param severity message importance
     * @return the hex color of the accent
     * @throws NullPointerException when {@code severity} is null or no theme is configured
     */
    private static String accent(Severity severity) {
        var palette = colors();
        return switch (Objects.requireNonNull(severity, "severity")) {
            case INFO -> palette.primary();
            case SUCCESS -> palette.success();
            case WARNING -> palette.warning();
            case ERROR -> palette.danger();
        };
    }

    /**
     * Reads the current text of a state and rejects a missing one. Only the value at creation is
     * checked; what the state receives later goes to the screen as it is.
     * @param state caller-owned text
     * @param name name of the argument, used in the error message
     * @throws NullPointerException when {@code state} is null
     * @throws IllegalArgumentException when the current value is null or blank
     */
    private static void requireText(ReadableState<String> state, String name) {
        String value = Objects.requireNonNull(state, name).get();
        if (value == null || value.isBlank()) throw new IllegalArgumentException(name + " must not be blank");
    }

    /**
     * Creates a non-modal, full-width status message: the severity name in bold (e.g. {@code INFO}),
     * followed by the message, on the theme surface color with a 1dp border in the accent color,
     * 6dp radius and 12dp padding. The severity name works as an accessible label, so the meaning
     * does not rely on color alone.
     * @param severity importance, which picks the accent color
     * @param message text of the alert
     * @return the alert card
     * @throws IllegalArgumentException when {@code message} is null or blank
     * @throws NullPointerException when {@code severity} is null
     */
    public static Card alert(Severity severity, String message) {
        return alert(severity, Objects.requireNonNull(severity, "severity").name(), message);
    }

    /**
     * Creates an alert with a fixed message and a title of its own in place of the severity name, e.g.
     * to show it in the user's language; otherwise the same as {@link #alert(Severity, String)}.
     * <pre>{@code
     * Material.alert(Material.Severity.SUCCESS, "Sucesso", "Dados salvos.");
     * }</pre>
     * @param severity importance, which picks the accent color
     * @param title bold text before the message; it should state the importance
     * @param message text of the alert
     * @return the alert card
     * @throws IllegalArgumentException when {@code message} is null or blank
     * @throws NullPointerException when {@code severity} is null
     */
    public static Card alert(Severity severity, String title, String message) {
        if (message == null || message.isBlank()) throw new IllegalArgumentException("message must not be blank");
        return alert(severity, title, new Text(message, new TextProps().textColor(colors().textPrimary())));
    }

    /**
     * Creates an alert whose message follows a state; same look as {@link #alert(Severity, String)}.
     * The severity is fixed.
     * @param severity importance, which picks the accent color and the bold label
     * @param messageState caller-owned message; its current value must not be blank
     * @return the alert card
     * @throws IllegalArgumentException when the current message is null or blank
     * @throws NullPointerException when {@code severity} or {@code messageState} is null
     */
    public static Card alert(Severity severity, ReadableState<String> messageState) {
        return alert(severity, Objects.requireNonNull(severity, "severity").name(), messageState);
    }

    /**
     * Creates an alert with a title of its own in place of the severity name, e.g. to show it in the
     * user's language; otherwise the same as {@link #alert(Severity, ReadableState)}. The title should
     * state the importance, so the meaning does not rely on color alone.
     * @param severity importance, which picks the accent color
     * @param title bold text before the message
     * @param messageState caller-owned message; its current value must not be blank
     * @return the alert card
     * @throws IllegalArgumentException when the current message is null or blank
     * @throws NullPointerException when {@code severity} or {@code messageState} is null
     */
    public static Card alert(Severity severity, String title, ReadableState<String> messageState) {
        requireText(messageState, "message");
        return alert(severity, title, new Text(messageState, new TextProps().textColor(colors().textPrimary())));
    }

    /**
     * Creates an alert with an action at the right end, after the message, such as a button to undo or
     * retry; otherwise the same as {@link #alert(Severity, String)}. The message wraps in the width left
     * by the action, so keep the action short. A tap on the action does not hide the alert.
     * <pre>{@code
     * Material.alert(Material.Severity.SUCCESS, "Item removed.",
     *         ButtonsPack.TextButton("UNDO", new ButtonsPack.Props().variant(ButtonVariant.SUCCESS).small().onClick(this::undo)));
     * }</pre>
     * @param severity importance, which picks the accent color
     * @param message text of the alert
     * @param action component with its own click, usually a small text button
     * @return the alert card
     * @throws IllegalArgumentException when {@code message} is null or blank
     * @throws NullPointerException when {@code severity} or {@code action} is null
     */
    public static Card alert(Severity severity, String message, Component action) {
        return alert(severity, Objects.requireNonNull(severity, "severity").name(), message, action);
    }

    /**
     * Creates an alert with a title of its own and an action; see
     * {@link #alert(Severity, String, String)} and {@link #alert(Severity, String, Component)}.
     * @param severity importance, which picks the accent color
     * @param title bold text before the message; it should state the importance
     * @param message text of the alert
     * @param action component with its own click, usually a small text button
     * @return the alert card
     * @throws IllegalArgumentException when {@code message} is null or blank
     * @throws NullPointerException when {@code severity} or {@code action} is null
     */
    public static Card alert(Severity severity, String title, String message, Component action) {
        if (message == null || message.isBlank()) throw new IllegalArgumentException("message must not be blank");
        return alertCard(severity, withAction(alertText(severity, title,
                new Text(message, new TextProps().textColor(colors().textPrimary()))), action));
    }

    /**
     * Creates an alert with an action whose message follows a state; see
     * {@link #alert(Severity, ReadableState)} and {@link #alert(Severity, String, Component)}.
     * @param severity importance, which picks the accent color and the bold label
     * @param messageState caller-owned message; its current value must not be blank
     * @param action component with its own click, usually a small text button
     * @return the alert card
     * @throws IllegalArgumentException when the current message is null or blank
     * @throws NullPointerException when an argument is null
     */
    public static Card alert(Severity severity, ReadableState<String> messageState, Component action) {
        return alert(severity, Objects.requireNonNull(severity, "severity").name(), messageState, action);
    }

    /**
     * Creates an alert with a title of its own and an action, whose message follows a state; see
     * {@link #alert(Severity, String, ReadableState)} and {@link #alert(Severity, String, Component)}.
     * @param severity importance, which picks the accent color
     * @param title bold text before the message; it should state the importance
     * @param messageState caller-owned message; its current value must not be blank
     * @param action component with its own click, usually a small text button
     * @return the alert card
     * @throws IllegalArgumentException when the current message is null or blank
     * @throws NullPointerException when {@code severity}, {@code messageState} or {@code action} is null
     */
    public static Card alert(Severity severity, String title, ReadableState<String> messageState, Component action) {
        requireText(messageState, "message");
        return alertCard(severity, withAction(alertText(severity, title,
                new Text(messageState, new TextProps().textColor(colors().textPrimary()))), action));
    }

    /**
     * Builds the alert without an action, shared with the snackbars.
     * @param severity importance, which picks the accent color
     * @param title bold text before the message
     * @param message message already styled
     * @return the alert card
     */
    private static Card alert(Severity severity, String title, Text message) {
        return alertCard(severity, alertText(severity, title, message));
    }

    /**
     * Places the title before the message.
     * @param severity importance, which picks the title color
     * @param title bold text before the message
     * @param message message already styled
     * @return the row with both texts
     */
    private static Row alertText(Severity severity, String title, Text message) {
        return new Row(new RowProps().spacingOf(8).fillWidth()).children(
                new Text(title, new TextProps().bold().textColor(accent(severity))),
                // Takes the width left by the title, so a long message wraps inside the card.
                new Column(new ColumnProps().fillWidth()).children(message));
    }

    /**
     * Places the action at the right end, vertically centered with the texts.
     * @param text title and message
     * @param action caller's component
     * @return the row with the texts and the action
     */
    private static Row withAction(Row text, Component action) {
        return new Row(new RowProps().spacingOf(8).fillWidth().centerVertically()).children(
                new Column(new ColumnProps().fillWidth()).children(text), Objects.requireNonNull(action, "action"));
    }

    /**
     * Builds the bordered surface shared by the alerts.
     * @param severity importance, which picks the border color
     * @param content texts and the optional action
     * @return the alert card
     */
    private static Card alertCard(Severity severity, Component content) {
        return new Card(content, new CardProps().bgColor(colors().surface()).borderColor(accent(severity))
                .borderWidth(1).borderRadius(6).paddingAll(12).fillWidth());
    }

    /**
     * Creates a popup over the screen whose content is placed on a {@link #paper(Component)} surface.
     * Set the state to true to open it; a tap outside, the system Back or setting it to false closes
     * it. It can go anywhere in the screen tree and takes no space there.
     * @param open caller-owned visibility flag
     * @param content dialog body
     * @return the popup
     * @throws NullPointerException when {@code open} or {@code content} is null
     */
    public static Modal dialog(State<Boolean> open, Component content) {
        return new Modal(Objects.requireNonNull(open, "open"), paper(content));
    }

    /**
     * Creates a popup that asks for a decision, like the Jetpack Compose {@code AlertDialog}: title,
     * message and two buttons at the end, on the theme surface color. It opens and closes as
     * {@link #dialog(State, Component)}. The buttons do not close it by themselves, so their actions
     * must set {@code open} to false.
     * <pre>{@code
     * Material.alertDialog(open, "Clear the list?", message,
     *         ButtonsPack.TextButton("Clear", ButtonVariant.DANGER, this::clear),
     *         ButtonsPack.TextButton("Cancel", ButtonVariant.PRIMARY, () -> open.set(false)));
     * }</pre>
     * @param open caller-owned visibility flag
     * @param title short question or statement
     * @param messageState caller-owned details; the current value must not be blank
     * @param confirm button that accepts, placed last
     * @param dismiss button that refuses, placed before {@code confirm}
     * @return the popup
     * @throws IllegalArgumentException when the title or the current message is null or blank
     * @throws NullPointerException when another argument is null
     */
    public static Modal alertDialog(State<Boolean> open, String title, ReadableState<String> messageState,
                                    Button confirm, Button dismiss) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title must not be blank");
        requireText(messageState, "message");
        Objects.requireNonNull(confirm, "confirm");
        Objects.requireNonNull(dismiss, "dismiss");
        return new Modal(Objects.requireNonNull(open, "open"), new Card(
                new Column(new ColumnProps().fillWidth()).children(
                        new Text(title, new TextProps().fontSize(20).bold().textColor(colors().textPrimary())),
                        new SpacerVertical(12),
                        new Text(messageState, new TextProps().fontSize(14).textColor(colors().textSecondary())),
                        new SpacerVertical(20),
                        new Row(new RowProps().fillWidth().spacingOf(8).rightHorizontally()).children(dismiss, confirm)),
                new CardProps().fillWidth().elevation(0).bgColor(colors().surface()).borderRadius(24).paddingAll(24)));
    }

    /**
     * Creates a small status label, suitable for filters and metadata: a pill (16dp radius, 10dp by
     * 5dp padding) filled with the accent color, with the text in the surface color.
     * @param label chip text
     * @param severity importance, which picks the fill color
     * @return the chip card
     * @throws IllegalArgumentException when {@code label} is null or blank
     * @throws NullPointerException when {@code severity} is null
     */
    public static Card chip(String label, Severity severity) {
        if (label == null || label.isBlank()) throw new IllegalArgumentException("label must not be blank");
        return chip(new Text(label, new TextProps().textColor(colors().surface())), severity);
    }

    /**
     * Creates a chip whose text follows a state; same look as {@link #chip(String, Severity)}. The
     * severity, and so the fill color, is fixed.
     * @param label caller-owned chip text; its current value must not be blank
     * @param severity importance, which picks the fill color
     * @return the chip card
     * @throws IllegalArgumentException when the current label is null or blank
     * @throws NullPointerException when {@code label} or {@code severity} is null
     */
    public static Card chip(ReadableState<String> label, Severity severity) {
        requireText(label, "label");
        return chip(new Text(label, new TextProps().textColor(colors().surface())), severity);
    }

    /**
     * Builds the pill shared by the chip overloads.
     * @param text text already styled
     * @param severity importance, which picks the fill color
     * @return the chip card
     */
    private static Card chip(Text text, Severity severity) {
        return new Card(text, new CardProps().bgColor(accent(severity)).borderRadius(16).paddingLeft(10)
                .paddingRight(10).paddingTop(5).paddingDown(5));
    }

    /**
     * Overlays a numbered marker on the top-right corner of a component, e.g. unread notifications on a
     * bell icon. The marker is an {@code INFO} chip. Counts above 99 are shown as {@code "99+"} to
     * keep the badge small; zero or negative counts hide it, returning the content alone in a
     * {@code Stack}. The count is fixed; use
     * {@link #badge(Component, ReadableState)} for one that changes.
     * @param content component that receives the marker
     * @param count number to display
     * @return a Stack with the content and, when {@code count > 0}, the marker
     * @throws NullPointerException when {@code content} is null
     */
    public static Component badge(Component content, int count) {
        Objects.requireNonNull(content, "content");
        var stack = new Stack().children(content);
        if (count > 0) {
            stack.childInCorner(chip(badgeText(count), Severity.INFO), Stack.Corner.TOP_RIGHT, 0);
        }
        return stack;
    }

    /**
     * Overlays a marker that follows a counter; same look and limits as {@link #badge(Component, int)}.
     * The marker appears when the count becomes positive and disappears at zero, below zero or null.
     * @param content component that receives the marker
     * @param count caller-owned number to display
     * @return a Stack with the content and the conditional marker
     * @throws NullPointerException when {@code content} or {@code count} is null
     */
    public static Component badge(Component content, ReadableState<Integer> count) {
        Objects.requireNonNull(content, "content");
        Objects.requireNonNull(count, "count");
        // The Column keeps an elevated content, such as an avatar card, from being drawn over the marker.
        return new Stack().children(new Column().children(content)).childInCorner(
                Show.when(count.map(value -> value != null && value > 0),
                        () -> chip(count.map(value -> badgeText(value == null ? 0 : value)), Severity.INFO)),
                Stack.Corner.TOP_RIGHT, 0);
    }

    /**
     * Formats a badge count.
     * @param count number to display
     * @return the number, or {@code "99+"} above 99
     */
    private static String badgeText(int count) {
        return count > 99 ? "99+" : Integer.toString(count);
    }

    /**
     * Creates a rounded avatar showing a person's initials in bold, upper case, on the theme primary
     * color.
     * @param initials one to three characters, e.g. {@code "dg"} (shown as {@code DG})
     * @return the avatar card
     * @throws IllegalArgumentException when {@code initials} is null, blank or longer than three
     * characters
     */
    public static Card avatar(String initials) {
        requireInitials(initials);
        return avatar(new Text(initials.toUpperCase(),
                new TextProps().bold().textColor(colors().surface())));
    }

    /**
     * Creates an avatar whose initials follow a state; same look as {@link #avatar(String)}. Later
     * values are also shown in upper case, but their length is not checked.
     * @param initials caller-owned initials; the current value must have one to three characters
     * @return the avatar card
     * @throws NullPointerException when {@code initials} is null
     * @throws IllegalArgumentException when the current value is null, blank or longer than three
     * characters
     */
    public static Card avatar(ReadableState<String> initials) {
        requireInitials(Objects.requireNonNull(initials, "initials").get());
        return avatar(new Text(initials.map(value -> value == null ? "" : value.toUpperCase()),
                new TextProps().bold().textColor(colors().surface())));
    }

    /**
     * Rejects initials that do not fit the avatar.
     * @param initials text to check
     * @throws IllegalArgumentException when it is null, blank or longer than three characters
     */
    private static void requireInitials(String initials) {
        if (initials == null || initials.isBlank() || initials.length() > 3) {
            throw new IllegalArgumentException("initials must contain one to three characters");
        }
    }

    /**
     * Builds the round surface shared by the avatar overloads.
     * @param text initials already styled
     * @return the avatar card
     */
    private static Card avatar(Text text) {
        return new Card(text, new CardProps().bgColor(colors().primary()).borderRadius(24).paddingAll(10));
    }

    /**
     * Creates a navigation trail such as {@code Início / Componentes / Material}: labels separated by
     * slashes, 8dp apart. The last label, the current page, uses the primary text color and the others
     * the secondary text color. The labels are plain text, not links.
     * @param labels trail from the root to the current page
     * @return a Row with the labels and separators
     * @throws NullPointerException when {@code labels} is null
     * @throws IllegalArgumentException when the list is empty or a label is null or blank
     */
    public static Row breadcrumbs(List<String> labels) {
        Objects.requireNonNull(labels, "labels");
        if (labels.isEmpty()) throw new IllegalArgumentException("breadcrumbs requires a label");
        var row = new Row(new RowProps().spacingOf(8));
        for (int index = 0; index < labels.size(); index++) {
            String label = labels.get(index);
            if (label == null || label.isBlank()) throw new IllegalArgumentException("breadcrumb label is blank");
            if (index > 0) row.c_child(new Text("/", new TextProps().textColor(colors().textSecondary())));
            row.c_child(new Text(label, new TextProps().textColor(index == labels.size() - 1
                    ? colors().textPrimary() : colors().textSecondary())));
        }
        return row;
    }

    /**
     * Creates a navigation trail whose labels follow states; same look as {@link #breadcrumbs(List)}.
     * The number of labels is fixed. For a label that never changes, pass {@code State.of("Home")}.
     * @param labels caller-owned labels, from the root to the current page
     * @return a Row with the labels and separators
     * @throws NullPointerException when {@code labels} or one of its states is null
     * @throws IllegalArgumentException when there are no labels or a current value is null or blank
     */
    @SafeVarargs
    public static Row breadcrumbs(ReadableState<String>... labels) {
        Objects.requireNonNull(labels, "labels");
        if (labels.length == 0) throw new IllegalArgumentException("breadcrumbs requires a label");
        var row = new Row(new RowProps().spacingOf(8));
        for (int index = 0; index < labels.length; index++) {
            requireText(labels[index], "breadcrumb label");
            if (index > 0) row.c_child(new Text("/", new TextProps().textColor(colors().textSecondary())));
            row.c_child(new Text(labels[index], new TextProps().textColor(index == labels.length - 1
                    ? colors().textPrimary() : colors().textSecondary())));
        }
        return row;
    }

    /**
     * Places related buttons side by side, 4dp apart.
     * @param buttons buttons in display order
     * @return a Row with the buttons
     * @throws NullPointerException when {@code buttons} is null
     * @throws IllegalArgumentException when the list is empty
     */
    public static Row buttonGroup(List<Button> buttons) {
        Objects.requireNonNull(buttons, "buttons");
        if (buttons.isEmpty()) throw new IllegalArgumentException("buttonGroup requires a button");
        return new Row(new RowProps().spacingOf(4)).items(buttons);
    }

    /**
     * Creates the icon-only action button of a screen. It is currently a regular
     * {@code ButtonsPack.IconButton}: no floating position, elevation or circular shape is applied.
     * @param icon icon definition shown on the button
     * @param accessibleLabel name read by screen readers
     * @param action action run when the button is activated
     * @return the button
     * @throws IllegalArgumentException when {@code accessibleLabel} is null or blank
     */
    public static Button floatingActionButton(Icon icon, String accessibleLabel, Runnable action) {
        return ButtonsPack.IconButton(icon, accessibleLabel, action);
    }

    /**
     * Creates the same button as {@link #floatingActionButton(Icon, String, Runnable)} with an
     * accessible name that follows a state, e.g. for an action that switches between play and pause.
     * The icon is fixed. A Megalodonte Android button has a fixed name, so a new button replaces the
     * current one when the state changes; that is why this returns a {@link Component}.
     * @param icon icon definition shown on the button
     * @param accessibleLabel caller-owned name read by screen readers; it must never be blank
     * @param action action run when the button is activated
     * @return the button, inside a Column
     * @throws NullPointerException when {@code accessibleLabel} is null
     * @throws IllegalArgumentException when the current name is null or blank
     */
    public static Component floatingActionButton(Icon icon, ReadableState<String> accessibleLabel, Runnable action) {
        requireText(accessibleLabel, "accessibleLabel");
        return new Column().items(accessibleLabel.map(List::of), label -> floatingActionButton(icon, label, action));
    }

    /**
     * Creates a horizontal separator line between sections.
     * @return the line
     */
    public static Component divider() {
        return new Column(new ColumnProps().height(1).fillWidth().bgColor(colors().border()));
    }

    /**
     * Wraps content in a surface: theme surface color, 6dp radius and 16dp padding.
     * @param content component placed on the surface
     * @return the card
     * @throws NullPointerException when {@code content} is null
     */
    public static Card paper(Component content) {
        return new Card(Objects.requireNonNull(content, "content"),
                new CardProps().bgColor(colors().surface()).borderRadius(6).paddingAll(16));
    }

    /**
     * Places a controlled message over the current screen content: while {@code open} is true an
     * {@link #alert(Severity, String)} appears 16dp from the bottom-left corner of {@code content}.
     * Wrap the screen (or the area the message belongs to) with it. Unlike on desktop, the alert is
     * created together with the snackbar, so an invalid message is reported right away. The message
     * stays until the caller sets {@code open} to false; use
     * {@link #snackbar(Component, State, Severity, String, long)} to close it after a time.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag
     * @param severity importance of the message
     * @param message text of the message; must not be blank
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when {@code content}, {@code open} or {@code severity} is null
     * @throws IllegalArgumentException when {@code message} is null or blank
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity, String message) {
        return snackbar(content, open, alert(severity, message), 0);
    }

    /**
     * Places a controlled message, whose text follows a state, over the current screen content. It
     * works as {@link #snackbar(Component, State, Severity, String)}, but the state may be blank while
     * the snackbar is closed: set the text before setting {@code open} to true.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag
     * @param severity importance of the message
     * @param message caller-owned text of the message; its values must not be null
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when an argument is null
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity,
                                 ReadableState<String> message) {
        return snackbar(content, open, severity, message, 0);
    }

    /**
     * Places a message that closes itself over the current screen content. It works as
     * {@link #snackbar(Component, State, Severity, String)} and sets {@code open} back to false after
     * {@code durationMillis}. The time starts when {@code open} becomes true, or when the screen
     * appears if it already is, and restarts each time the message is opened again. Setting
     * {@code open} to false earlier closes it and cancels the timer; so does leaving the screen.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag; set to false when the time is up
     * @param severity importance of the message
     * @param message text of the message; must not be blank
     * @param durationMillis time on screen, in milliseconds; zero or less disables the timeout
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when {@code content}, {@code open} or {@code severity} is null
     * @throws IllegalArgumentException when {@code message} is null or blank
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity,
                                 String message, long durationMillis) {
        return snackbar(content, open, alert(severity, message), durationMillis);
    }

    /**
     * Places a message that closes itself, with text that follows a state, over the current screen
     * content. It joins {@link #snackbar(Component, State, Severity, ReadableState)} with the timeout of
     * {@link #snackbar(Component, State, Severity, String, long)}. Changing the text does not restart
     * the time.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag; set to false when the time is up
     * @param severity importance of the message
     * @param message caller-owned text of the message; its values must not be null
     * @param durationMillis time on screen, in milliseconds; zero or less disables the timeout
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when an argument is null
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity,
                                 ReadableState<String> message, long durationMillis) {
        return snackbar(content, open, severity, Objects.requireNonNull(severity, "severity").name(), message,
                durationMillis);
    }

    /**
     * Places a message that closes itself, with a title of its own in place of the severity name, e.g.
     * to show it in the user's language; otherwise the same as
     * {@link #snackbar(Component, State, Severity, String, long)}.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag; set to false when the time is up
     * @param severity importance, which picks the accent color
     * @param title bold text before the message; it should state the importance
     * @param message text of the message; must not be blank
     * @param durationMillis time on screen, in milliseconds; zero or less disables the timeout
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when {@code content}, {@code open} or {@code severity} is null
     * @throws IllegalArgumentException when {@code message} is null or blank
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity, String title,
                                 String message, long durationMillis) {
        return snackbar(content, open, alert(severity, title, message), durationMillis);
    }

    /**
     * Places a message that closes itself, with a title of its own and text that follows a state;
     * otherwise the same as {@link #snackbar(Component, State, Severity, ReadableState, long)}.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag; set to false when the time is up
     * @param severity importance, which picks the accent color
     * @param title bold text before the message; it should state the importance
     * @param message caller-owned text of the message; its values must not be null
     * @param durationMillis time on screen, in milliseconds; zero or less disables the timeout
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when {@code content}, {@code open}, {@code severity} or
     * {@code message} is null
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity, String title,
                                 ReadableState<String> message, long durationMillis) {
        return snackbar(content, open, alert(severity, title, new Text(
                Objects.requireNonNull(message, "message"), new TextProps().textColor(colors().textPrimary()))),
                durationMillis);
    }

    /**
     * Lays an alert over the content, with an optional timeout.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag
     * @param alert message already built
     * @param durationMillis time on screen; zero or less disables the timeout
     * @return a Stack with the content and the conditional alert
     */
    private static Stack snackbar(Component content, State<Boolean> open, Card alert, long durationMillis) {
        Objects.requireNonNull(content, "content");
        Objects.requireNonNull(open, "open");
        ReadableState<Boolean> visible = durationMillis > 0
                ? new AutoDismiss(open, durationMillis, AutoDismiss.MAIN_THREAD) : open;
        return new Stack().children(content)
                .childInCorner(Show.when(visible, () -> alert), Stack.Corner.BOTTOM_LEFT, 16);
    }

    /**
     * Creates an on/off switch; same as {@code InputsPack.switchControl}.
     * @param accessibleLabel label shown beside the switch and read by screen readers
     * @param selected caller-owned on/off flag
     * @return the switch
     */
    public static Switch switchControl(String accessibleLabel, State<Boolean> selected) {
        return new Switch(accessibleLabel, selected);
    }

    /**
     * Creates an on/off switch whose label follows a state; otherwise the same as
     * {@link #switchControl(String, State)}. A Megalodonte Android switch has a fixed label, so a new
     * switch, bound to the same {@code selected}, replaces the current one when the label changes;
     * that is why this returns a {@link Component}.
     * @param accessibleLabel caller-owned label, shown beside the switch and read by screen readers; it
     * must never be blank
     * @param selected caller-owned on/off flag
     * @return the switch, inside a Column
     * @throws NullPointerException when {@code accessibleLabel} or {@code selected} is null
     * @throws IllegalArgumentException when the current label is null or blank
     */
    public static Component switchControl(ReadableState<String> accessibleLabel, State<Boolean> selected) {
        requireText(accessibleLabel, "accessibleLabel");
        Objects.requireNonNull(selected, "selected");
        return new Column().items(accessibleLabel.map(List::of), label -> new Switch(label, selected));
    }

    /**
     * Creates a determinate progress bar.
     * @param percent caller-owned progress from 0 to 100
     * @return the progress bar
     * @throws NullPointerException when {@code percent} is null
     */
    public static ProgressBar progress(State<Integer> percent) {
        return new ProgressBar(Objects.requireNonNull(percent, "percent"));
    }
}
