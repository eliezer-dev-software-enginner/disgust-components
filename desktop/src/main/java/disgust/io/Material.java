package disgust.io;

import disgust.icons.Icon;
import javafx.animation.PauseTransition;
import javafx.scene.control.TabPane;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleButton;
import javafx.util.Duration;
import megalodonte.Show;
import megalodonte.base.UI;
import megalodonte.base.async.RunnableThrowing;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.state.SubscriptionScope;
import megalodonte.base.theme.ThemeColors;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.*;
import megalodonte.components.layout_components.Row;
import megalodonte.components.layout_components.Stack;
import megalodonte.props.CardProps;
import megalodonte.props.RowProps;
import megalodonte.props.TextProps;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Material-style compositions built entirely from native Megalodonte components.
 * <p>Colors come from the active Megalodonte theme (primary, success, warning, danger, surface and
 * text colors) and are read when each component is created, so the theme must be configured
 * first. Factories validate their text arguments and throw {@link IllegalArgumentException} for
 * blank labels, so an empty status never reaches the screen.</p>
 * <p>Factories that show text also accept a {@link ReadableState}: the component follows the state
 * without being rebuilt by the caller. In those overloads only the value at creation is validated;
 * keep later values non-null and non-blank.</p>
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
     * @return the CSS color of the accent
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
     * followed by the message, on the theme surface color with a 1px border in the accent color,
     * 6px radius and 12px padding. The severity name works as an accessible label, so the meaning
     * does not rely on color alone.
     * @param severity importance, which picks the accent color
     * @param message text of the alert
     * @return the alert card
     * @throws IllegalArgumentException when {@code message} is null or blank
     * @throws NullPointerException when {@code severity} is null
     */
    public static Card alert(Severity severity, String message) {
        Objects.requireNonNull(severity);
        if (message == null || message.isBlank()) throw new IllegalArgumentException("message must not be blank");
        return new Card(new Row(new RowProps().spacingOf(8)).children(
                new Text(severity.name(), new TextProps().bold().textColor(accent(severity))),
                new Text(message, new TextProps().textColor(colors().textPrimary()))),
                new CardProps().bgColor(colors().surface()).borderColor(accent(severity))
                        .borderWidth(1).borderRadius(6).paddingAll(12).fillWidth());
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
        Objects.requireNonNull(severity);
        Objects.requireNonNull(messageState);
        String message = messageState.get();
        if (message == null || message.isBlank()) throw new IllegalArgumentException("message must not be blank");
        return new Card(new Row(new RowProps().spacingOf(8)).children(
                new Text(severity.name(), new TextProps().bold().textColor(accent(severity))),
                new Text(messageState, new TextProps().textColor(colors().textPrimary()))),
                new CardProps().bgColor(colors().surface()).borderColor(accent(severity))
                        .borderWidth(1).borderRadius(6).paddingAll(12).fillWidth());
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
        Objects.requireNonNull(severity);
        Objects.requireNonNull(messageState);
        String message = messageState.get();
        if (message == null || message.isBlank()) throw new IllegalArgumentException("message must not be blank");
        return new Card(new Row(new RowProps().spacingOf(8)).children(
                new Text(title, new TextProps().bold().textColor(accent(severity))),
                new Text(messageState, new TextProps().textColor(colors().textPrimary()))),
                new CardProps().bgColor(colors().surface()).borderColor(accent(severity))
                        .borderWidth(1).borderRadius(6).paddingAll(12).fillWidth());
    }

    /**
     * Creates a small status label, suitable for filters and metadata: a pill (16px radius, 10px by
     * 5px padding) filled with the accent color, with the text in the surface color.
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
        return new Stack().children(content).childInCorner(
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
     * slashes, 8px apart. The last label, the current page, uses the primary text color and the others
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
            if (index > 0) row.r_child(new Text("/", new TextProps().textColor(colors().textSecondary())));
            row.r_child(new Text(label, new TextProps().textColor(index == labels.size() - 1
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
            if (index > 0) row.r_child(new Text("/", new TextProps().textColor(colors().textSecondary())));
            row.r_child(new Text(labels[index], new TextProps().textColor(index == labels.length - 1
                    ? colors().textPrimary() : colors().textSecondary())));
        }
        return row;
    }

    /**
     * Places related buttons side by side, 4px apart.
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
    public static Button floatingActionButton(Icon icon, String accessibleLabel, RunnableThrowing action) {
        return ButtonsPack.IconButton(icon, accessibleLabel, action);
    }

    /**
     * Creates the same button as {@link #floatingActionButton(Icon, String, RunnableThrowing)} with an
     * accessible name that follows a state, e.g. for an action that switches between play and pause.
     * The icon is fixed.
     * @param icon icon definition shown on the button
     * @param accessibleLabel caller-owned name read by screen readers; its current value must not be blank
     * @param action action run when the button is activated
     * @return the button
     * @throws NullPointerException when {@code icon} or {@code accessibleLabel} is null
     * @throws IllegalArgumentException when the current name is null or blank
     */
    public static Button floatingActionButton(Icon icon, ReadableState<String> accessibleLabel,
                                              RunnableThrowing action) {
        requireText(accessibleLabel, "accessibleLabel");
        var button = ButtonsPack.IconButton(icon, accessibleLabel.get(), action);
        accessibleLabel.subscribe(button.getJavaFxNode()::setAccessibleText);
        return button;
    }

    /**
     * Creates a horizontal separator line between sections.
     * @return the line
     */
    public static LineHorizontal divider() { return new LineHorizontal(); }

    /**
     * Wraps content in a surface: theme surface color, 6px radius and 16px padding.
     * @param content component placed on the surface
     * @return the card
     * @throws NullPointerException when {@code content} is null
     */
    public static Card paper(Component content) {
        return new Card(Objects.requireNonNull(content, "content"),
                new CardProps().bgColor(colors().surface()).borderRadius(6).paddingAll(16));
    }

    /**
     * Creates a modal dialog whose content is placed on a {@link #paper(Component)} surface.
     * Visibility is controlled by the state: set it to true to show the dialog and false to close it.
     * @param open caller-owned visibility flag
     * @param content dialog body
     * @return the modal
     * @throws NullPointerException when {@code open} or {@code content} is null
     */
    public static Modal dialog(State<Boolean> open, Component content) {
        return new Modal(Objects.requireNonNull(open, "open"), paper(content));
    }

    /**
     * Places a controlled message over the current screen content: while {@code open} is true an
     * {@link #alert(Severity, String)} appears 16px from the bottom-left corner of {@code content}.
     * Wrap the screen (or the area the message belongs to) with it. The alert is created only when it
     * is first shown, so an invalid severity or message is reported then, not when the snackbar is
     * built. The message stays until the caller sets {@code open} to false; use
     * {@link #snackbar(Component, State, Severity, String, long)} to close it after a time.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag
     * @param severity importance of the message
     * @param message text of the message; must not be blank
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when {@code content} or {@code open} is null
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity, String message) {
        return new Stack().children(Objects.requireNonNull(content, "content"))
                .childInCorner(Show.when(Objects.requireNonNull(open, "open"), () -> alert(severity, message)),
                        Stack.Corner.BOTTOM_LEFT, 16);
    }

    /**
     * Places a controlled message, whose text follows a state, over the current screen content. It
     * works as {@link #snackbar(Component, State, Severity, String)}: the state may be blank while the
     * snackbar is closed, but must have text before {@code open} becomes true for the first time.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag
     * @param severity importance of the message
     * @param message caller-owned text of the message
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when {@code content} or {@code open} is null
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity, ReadableState<String> message) {
        return new Stack().children(Objects.requireNonNull(content, "content"))
                .childInCorner(Show.when(Objects.requireNonNull(open, "open"), () -> alert(severity, message)),
                        Stack.Corner.BOTTOM_LEFT, 16);
    }

    /**
     * Places a message that closes itself over the current screen content. It works as
     * {@link #snackbar(Component, State, Severity, String)} and sets {@code open} back to false after
     * {@code durationMillis}.
     * The time starts when {@code open} becomes true, or right away if it already is, and restarts each
     * time the message is opened again. Setting {@code open} to false earlier closes it and cancels
     * the timer; so does leaving the screen, when the snackbar is built while a screen is rendered.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag; set to false when the time is up
     * @param severity importance of the message
     * @param message text of the message; must not be blank
     * @param durationMillis time on screen, in milliseconds; zero or less disables the timeout
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when {@code content} or {@code open} is null
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity,
                                 String message, long durationMillis) {
        Objects.requireNonNull(content, "content");
        Objects.requireNonNull(open, "open");
        State<Boolean> state = Objects.requireNonNull(open, "open");

        if (durationMillis <= 0) {
            return snackbar(content, state, severity, message);
        }

        AtomicReference<PauseTransition> timerRef = new AtomicReference<>();

        Runnable cancelTimer = () -> {
            PauseTransition current = timerRef.getAndSet(null);
            if (current != null) {
                current.stop();
            }
        };

        Runnable scheduleDismiss = () -> UI.runOnUi(() -> {
            cancelTimer.run();
            PauseTransition timer = new PauseTransition(Duration.millis(durationMillis));
            timer.setOnFinished(e -> {
                timerRef.compareAndSet(timer, null);
                state.set(false);
            });
            timerRef.set(timer);
            timer.playFromStart();
        });

        try {
            SubscriptionScope.onClose(cancelTimer);
        } catch (RuntimeException ignored) {
            // Fora de um escopo de renderização ativo
        }

        state.subscribe(isOpen -> {
            if (Boolean.TRUE.equals(isOpen)) {
                scheduleDismiss.run();
            } else {
                UI.runOnUi(cancelTimer);
            }
        });

        // Dispara o timer já na montagem se o state inicial vier true
        if (Boolean.TRUE.equals(state.get())) {
            scheduleDismiss.run();
        }

        return new Stack().children(content)
                .childInCorner(Show.when(state, () -> alert(severity, message)),
                        Stack.Corner.BOTTOM_LEFT, 16);
    }

    /**
     * Places a message that closes itself, with text that follows a state, over the current screen
     * content. It joins {@link #snackbar(Component, State, Severity, ReadableState)} with the timeout of
     * {@link #snackbar(Component, State, Severity, String, long)}. Changing the text does not restart
     * the time.
     * @param content component the message is laid over
     * @param open caller-owned visibility flag; set to false when the time is up
     * @param severity importance of the message
     * @param message caller-owned text of the message; its current value must not be null
     * @param durationMillis time on screen, in milliseconds; zero or less disables the timeout
     * @return a Stack with the content and the conditional alert
     * @throws NullPointerException when {@code content}, {@code open}, {@code message} or the current
     * message is null
     */
    public static Stack snackbar(Component content, State<Boolean> open, Severity severity,
                                 ReadableState<String> message, long durationMillis) {
        Objects.requireNonNull(content, "content");
        Objects.requireNonNull(open, "open");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(message.get(), "message content");

        State<Boolean> state = Objects.requireNonNull(open, "open");

        if (durationMillis <= 0) {
            return snackbar(content, state, severity, message);
        }

        AtomicReference<PauseTransition> timerRef = new AtomicReference<>();

        Runnable cancelTimer = () -> {
            PauseTransition current = timerRef.getAndSet(null);
            if (current != null) {
                current.stop();
            }
        };

        Runnable scheduleDismiss = () -> UI.runOnUi(() -> {
            cancelTimer.run();
            PauseTransition timer = new PauseTransition(Duration.millis(durationMillis));
            timer.setOnFinished(e -> {
                timerRef.compareAndSet(timer, null);
                state.set(false);
            });
            timerRef.set(timer);
            timer.playFromStart();
        });

        try {
            SubscriptionScope.onClose(cancelTimer);
        } catch (RuntimeException ignored) {
            // Fora de um escopo de renderização ativo
        }

        state.subscribe(isOpen -> {
            if (Boolean.TRUE.equals(isOpen)) {
                scheduleDismiss.run();
            } else {
                UI.runOnUi(cancelTimer);
            }
        });

        // Dispara o timer já na montagem se o state inicial vier true
        if (Boolean.TRUE.equals(state.get())) {
            scheduleDismiss.run();
        }

        return new Stack().children(content)
                .childInCorner(Show.when(state, () -> alert(severity, message)),
                        Stack.Corner.BOTTOM_LEFT, 16);
    }

    /**
     * Creates a collapsible section whose body is shown while {@code expanded} is true.
     * @param title header text, clicked to toggle the section
     * @param content body of the section
     * @param expanded caller-owned expanded flag
     * @return the accordion
     */
    public static Accordion accordion(String title, Component content, State<Boolean> expanded) {
        return new Accordion(title, content, expanded);
    }

    /**
     * Creates a collapsible section whose title follows a state; otherwise the same as
     * {@link #accordion(String, Component, State)}.
     * @param title caller-owned header text; its current value must not be blank
     * @param content body of the section
     * @param expanded caller-owned expanded flag
     * @return the accordion
     * @throws NullPointerException when {@code title} or {@code content} is null
     * @throws IllegalArgumentException when the current title is null or blank
     */
    public static Accordion accordion(ReadableState<String> title, Component content, State<Boolean> expanded) {
        requireText(title, "title");
        var accordion = new Accordion(title.get(), content, expanded);
        title.subscribe(((TitledPane) accordion.getJavaFxNode())::setText);
        return accordion;
    }

    /**
     * Creates a tab bar with one page per entry.
     * @param pages titles and contents, in display order
     * @param selected caller-owned index of the visible page, starting at 0
     * @return the tabs
     */
    public static Tabs tabs(List<Tabs.Page> pages, State<Integer> selected) {
        return new Tabs(pages, selected);
    }

    /**
     * A page of {@link #tabs(State, TabPage...)}.
     * @param title caller-owned tab title; its current value must not be blank
     * @param content component shown while the tab is selected
     */
    public record TabPage(ReadableState<String> title, Component content) {
        /**
         * Validates the page.
         * @throws NullPointerException when {@code title} or {@code content} is null
         * @throws IllegalArgumentException when the current title is null or blank
         */
        public TabPage {
            requireText(title, "title");
            Objects.requireNonNull(content, "content");
        }
    }

    /**
     * Creates a tab bar whose titles follow states, e.g. {@code Orders (3)}; otherwise the same as
     * {@link #tabs(List, State)}.
     * @param selected caller-owned index of the visible page, starting at 0
     * @param pages titles and contents, in display order
     * @return the tabs
     * @throws NullPointerException when {@code pages} or one of them is null
     * @throws IllegalArgumentException when there are no pages
     */
    public static Tabs tabs(State<Integer> selected, TabPage... pages) {
        var tabs = new Tabs(Arrays.stream(pages)
                .map(page -> new Tabs.Page(page.title().get(), page.content())).toList(), selected);
        var controls = ((TabPane) tabs.getJavaFxNode()).getTabs();
        for (int index = 0; index < pages.length; index++) {
            pages[index].title().subscribe(controls.get(index)::setText);
        }
        return tabs;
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
     * {@link #switchControl(String, State)}.
     * @param accessibleLabel caller-owned label, shown beside the switch and read by screen readers;
     * its current value must not be blank
     * @param selected caller-owned on/off flag
     * @return the switch
     * @throws NullPointerException when {@code accessibleLabel} or {@code selected} is null
     * @throws IllegalArgumentException when the current label is null or blank
     */
    public static Switch switchControl(ReadableState<String> accessibleLabel, State<Boolean> selected) {
        requireText(accessibleLabel, "accessibleLabel");
        var control = new Switch(accessibleLabel.get(), selected);
        var node = (ToggleButton) control.getJavaFxNode();
        accessibleLabel.subscribe(label -> {
            node.setText(label);
            node.setAccessibleText(label);
        });
        return control;
    }

    /**
     * Creates a horizontal slider bound to a numeric state.
     * @param min smallest selectable value
     * @param max largest selectable value
     * @param value caller-owned current value
     * @return the slider
     */
    public static Slider slider(double min, double max, State<Double> value) {
        return new Slider(min, max, value);
    }

    /**
     * Creates mutually exclusive, accessible choices bound to a value state.
     * @param accessibleLabel name of the group read by screen readers
     * @param options choices, in display order
     * @param selected caller-owned value of the chosen option
     * @return the radio group
     */
    public static RadioGroup radioGroup(String accessibleLabel, List<RadioGroup.Option> options,
                                        State<String> selected) {
        return new RadioGroup(accessibleLabel, options, selected);
    }

    /**
     * Creates mutually exclusive choices with a group name that follows a state; otherwise the same as
     * {@link #radioGroup(String, List, State)}. The option labels are fixed.
     * @param accessibleLabel caller-owned name of the group read by screen readers; its current value
     * must not be blank
     * @param options choices, in display order
     * @param selected caller-owned value of the chosen option
     * @return the radio group
     * @throws NullPointerException when an argument is null
     * @throws IllegalArgumentException when the current name is null or blank, or {@code options} is
     * empty or has repeated values
     */
    public static RadioGroup radioGroup(ReadableState<String> accessibleLabel, List<RadioGroup.Option> options,
                                        State<String> selected) {
        requireText(accessibleLabel, "accessibleLabel");
        var group = new RadioGroup(accessibleLabel.get(), options, selected);
        accessibleLabel.subscribe(group.getJavaFxNode()::setAccessibleText);
        return group;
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
