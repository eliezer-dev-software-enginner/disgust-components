package disgust.io;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import disgust.icons.AndroidIcon;
import disgust.icons.Icon;
import megalodonte.base.components.Component;
import megalodonte.base.state.ReadableState;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Circle;
import megalodonte.components.Clickable;
import megalodonte.components.DatePicker;
import megalodonte.components.Select;
import megalodonte.components.Text;
import megalodonte.components.inputs.Input;
import megalodonte.components.inputs.OnChangeResult;
import megalodonte.components.inputs.TextAreaInput;
import megalodonte.components.layout_components.Column;
import megalodonte.components.layout_components.Container;
import megalodonte.components.layout_components.Row;
import megalodonte.components.layout_components.Stack;
import megalodonte.props.ColumnProps;
import megalodonte.props.ContainerProps;
import megalodonte.props.DatePickerProps;
import megalodonte.props.InputProps;
import megalodonte.props.SelectProps;
import megalodonte.props.ShapeProps;
import megalodonte.props.TextProps;
import megalodonte.v2.Show;

/**
 * Declarative Disgust compositions sized for native Android layouts.
 * <p>The form factories return a full-width Column with a small label above the control
 * (6dp apart). Inputs use {@link #getInputProps(String)}: small font, theme surface background,
 * theme border and radius, 10dp padding, full width. Sizes and colors are read from the theme
 * when the component is created, so a component keeps them after a later theme switch.</p>
 * <p>Overloads delegate to the most complete variant of each family ({@code InputColumn} with
 * eight arguments, {@code SearchInput} and {@code SearchInputColumn} with an icon,
 * {@code SelectColumn} with seven arguments).</p>
 */
public final class Pack {
    /** Static factory; not instantiable. */
    private Pack() { }

    /** @return the theme body font size in effect now */
    private static int bodySize() { return ThemeManager.theme().typography().body(); }
    /** @return the theme small font size in effect now, used for labels and input text */
    private static int smallSize() { return ThemeManager.theme().typography().small(); }

    /** Builds a single line with a bold label followed by a value, both at the body size. No space
     * is added between them, so include it in {@code label} (e.g. {@code "Total: "}).
     * @param label bold leading text
     * @param value value shown through {@code toString()}; null is shown as empty
     * @return a Row with the two texts
     */
    public static Row TextWithDetails(String label, Object value) {
        return new Row().children(
                new Text(label, new TextProps().fontSize(bodySize()).bold()),
                new Text(value == null ? "" : value.toString(), new TextProps().fontSize(bodySize()))
        );
    }

    /** Builds a bold label with its value on the line below (4dp apart), both at the body size.
     * @param label bold heading
     * @param value text below; null is shown as empty
     * @return a Column with the two texts
     */
    public static Column TextColumn(String label, String value) {
        return new Column(new ColumnProps().spacingOf(4)).children(
                new Text(label, new TextProps().fontSize(bodySize()).bold()),
                new Text(value == null ? "" : value, new TextProps().fontSize(bodySize()))
        );
    }

    /** Builds a bold label followed by a reactive value that updates when the state changes. As in
     * {@link #TextWithDetails}, no space is added between them.
     * @param label bold leading text
     * @param value state whose current text is shown
     * @return a Row with the two texts
     * @throws NullPointerException when {@code value} is null
     */
    public static Row TextWithValue(String label, ReadableState<String> value) {
        return new Row().children(
                new Text(label, new TextProps().fontSize(bodySize()).bold()),
                new Text(Objects.requireNonNull(value), new TextProps().fontSize(bodySize()))
        );
    }

    /** Builds a bold screen or form title at the theme title size.
     * @param title text to show
     * @return the title Text
     */
    public static Text FormTitle(String title) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().title()).bold());
    }

    /** Builds a bold title at the theme title size with an explicit color.
     * @param title text to show
     * @param color CSS color for the text
     * @return the title Text
     */
    public static Text FormTitle(String title, String color) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().title()).bold().textColor(color));
    }

    /** Builds a regular-weight subtitle at the theme subtitle size.
     * @param title text to show
     * @return the subtitle Text
     */
    public static Text FormSubtitle(String title) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().subtitle()));
    }

    /** Builds a regular-weight subtitle at the theme subtitle size with an explicit color.
     * @param title text to show
     * @param color CSS color for the text
     * @return the subtitle Text
     */
    public static Text FormSubtitle(String title, String color) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().subtitle()).textColor(color));
    }

    /** Creates the default bordered Android input props with a visible placeholder.
     * Defaults: theme small font size, theme surface background, theme border color, width and
     * medium radius, 10dp padding on every side and full width. Callers may keep changing the
     * returned props, which are a new instance on each call.
     * @param placeholder hint shown at rest and when the value is empty
     * @return configured input props
     */
    public static InputProps getInputProps(String placeholder) {
        var theme = ThemeManager.theme();
        return new InputProps()
                .placeHolder(placeholder)
                .fontSize(theme.typography().small())
                .bgColor(theme.colors().surface())
                .borderColor(theme.colors().border())
                .borderWidth(theme.border().width())
                .borderRadius(theme.border().radiusMd())
                .paddingAll(10)
                .fillWidth();
    }

    /** Builds a labeled input.
     * Enabled, default colors, regular label; delegates to the eight-argument overload.
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @return a labeled input
     */
    public static Column InputColumn(String label, State<String> state, String placeholder) {
        return InputColumn(label, state, placeholder, false, null, null, true);
    }

    /** Builds a labeled input.
     * Delegates to the eight-argument overload with default colors and a regular label.
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @param disabled whether editing is unavailable
     * @return a labeled input
     */
    public static Column InputColumn(String label, State<String> state, String placeholder, boolean disabled) {
        return InputColumn(label, state, placeholder, disabled, null, null, true);
    }

    /** Builds a labeled input with a custom background color.
     * Delegates to the eight-argument overload, enabled and with a regular label.
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @param bgColor background color for the input control, or null for the default themed color
     * @return a labeled input
     */
    public static Column InputColumn(String label, State<String> state, String placeholder, String bgColor) {
        return InputColumn(label, state, placeholder, false, bgColor, null, true, false);
    }

    /** Builds a labeled input with a custom background color and optional bold label.
     * Delegates to the eight-argument overload, enabled and with the default text color.
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @param bgColor background color for the input control, or null for the default themed color
     * @param boldLabel whether the label should be rendered in bold
     * @return a labeled input
     */
    public static Column InputColumn(String label, State<String> state, String placeholder, String bgColor, boolean boldLabel) {
        return InputColumn(label, state, placeholder, false, bgColor, null, true, boldLabel);
    }

    /** Builds a labeled input with custom colors.
     * Delegates to the eight-argument overload, enabled and with a regular label.
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @param bgColor background color for the input control, or null for the default themed color
     * @param resourceColor text/icon color, or null for the theme default
     * @return a labeled input
     */
    public static Column InputColumn(String label, State<String> state, String placeholder, String bgColor, String resourceColor) {
        return InputColumn(label, state, placeholder, false, bgColor, resourceColor, true, false);
    }

    /** Builds a labeled input with full control over common options.
     * Delegates to the eight-argument overload with a regular label.
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @param disabled whether editing is unavailable
     * @param bgColor background color for the input control, or null for the default themed color
     * @param resourceColor text/icon color, or null for the theme default
     * @param fillWidth whether the input should fill the available width
     * @return a labeled input
     */
    public static Column InputColumn(String label, State<String> state, String placeholder, boolean disabled, String bgColor, String resourceColor, boolean fillWidth) {
        return InputColumn(label, state, placeholder, disabled, bgColor, resourceColor, fillWidth, false);
    }

    /** Builds a labeled input with full control over common options.
     * Starts from {@link #getInputProps(String)} and overrides only what is given. Since those
     * props already fill the width, {@code fillWidth = false} does not make the field narrower.
     * A disabled field cannot be focused or edited.
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @param disabled whether editing is unavailable
     * @param bgColor background color for the input control, or null for the default themed color
     * @param resourceColor text/icon color, or null for the theme default
     * @param fillWidth whether the input should fill the available width
     * @param boldLabel whether the label should be rendered in bold
     * @return a labeled input
     */
    public static Column InputColumn(String label, State<String> state, String placeholder, boolean disabled, String bgColor, String resourceColor, boolean fillWidth, boolean boldLabel) {
        var props = getInputProps(placeholder);
        // Android InputProps defaults to fill width (-1); positive width is the only explicit non-fill option.
        if (fillWidth) props.fillWidth();
        if (disabled) props.disable();
        if (bgColor != null) props.bgColor(bgColor);
        if (resourceColor != null) props.textColor(resourceColor);
        return labeled(label, new Input(state, props), boldLabel);
    }

    /** Builds a search input with the platform search icon before the placeholder.
     * Delegates to {@link #SearchInput(State, String, String, Icon)} with the theme background
     * and {@link AndroidIcon#SEARCH}.
     * @param state caller-owned search text
     * @param placeholder hint shown when the value is empty
     * @return a full-width search input whose keyboard shows the search action
     */
    public static Input SearchInput(State<String> state, String placeholder) {
        return SearchInput(state, placeholder, null, AndroidIcon.SEARCH);
    }

    /** Builds a search input with a custom icon, such as an application drawable.
     * Compared with {@link #getInputProps(String)} it uses the body font size, a taller padding
     * (14dp top and bottom, 16dp at the sides) and a 22dp icon 12dp before the text. The keyboard
     * shows a search key; chain {@code onKeyboardAction} or {@code onEnter} on the returned input
     * to react to it. The state updates on every keystroke.
     * @param state caller-owned search text
     * @param placeholder hint shown when the value is empty
     * @param bgColor background color for the input control, or null for the default themed color
     * @param icon icon shown before the text; without its own tint it follows the theme
     * @return a full-width search input whose keyboard shows the search action
     */
    public static Input SearchInput(State<String> state, String placeholder, String bgColor, Icon icon) {
        Objects.requireNonNull(icon, "icon");
        var props = getInputProps(placeholder)
                .fontSize(bodySize())
                .paddingTop(14).paddingDown(14).paddingLeft(16).paddingRight(16)
                .imeAction(InputProps.ImeAction.SEARCH);
        if (bgColor != null) props.bgColor(bgColor);
        return new Input(state, props).icon(icon.create(22, null));
    }

    /** Builds a labeled search input with the platform search icon.
     * Delegates to the six-argument overload with the theme background, a regular label and
     * {@link AndroidIcon#SEARCH}.
     * @param label text shown above the control
     * @param state caller-owned search text
     * @param placeholder hint shown when the value is empty
     * @return a labeled search input
     */
    public static Column SearchInputColumn(String label, State<String> state, String placeholder) {
        return SearchInputColumn(label, state, placeholder, null, false, AndroidIcon.SEARCH);
    }

    /** Builds a labeled search input with a custom background and optional bold label.
     * Delegates to the six-argument overload with {@link AndroidIcon#SEARCH}.
     * @param label text shown above the control
     * @param state caller-owned search text
     * @param placeholder hint shown when the value is empty
     * @param bgColor background color for the input control, or null for the default themed color
     * @param boldLabel whether the label should be rendered in bold
     * @return a labeled search input
     */
    public static Column SearchInputColumn(String label, State<String> state, String placeholder, String bgColor, boolean boldLabel) {
        return SearchInputColumn(label, state, placeholder, bgColor, boldLabel, AndroidIcon.SEARCH);
    }

    /** Builds a labeled search input with a custom icon.
     * Wraps {@link #SearchInput(State, String, String, Icon)} with a label above it.
     * @param label text shown above the control
     * @param state caller-owned search text
     * @param placeholder hint shown when the value is empty
     * @param bgColor background color for the input control, or null for the default themed color
     * @param boldLabel whether the label should be rendered in bold
     * @param icon icon shown before the text; without its own tint it follows the theme
     * @return a labeled search input
     */
    public static Column SearchInputColumn(String label, State<String> state, String placeholder, String bgColor, boolean boldLabel, Icon icon) {
        return labeled(label, SearchInput(state, placeholder, bgColor, icon), boldLabel);
    }

    /** Builds a labeled input that accepts digits only: every other character is removed as it is
     * typed, and the state holds the same digits shown (e.g. typing {@code 12a3} keeps {@code 123}).
     * Suited to integer quantities and codes; leading zeros are kept.
     * @param label       text shown above the control
     * @param state       caller-owned digits
     * @param placeholder hint shown when the value is empty
     * @return a labeled numeric input
     */
    public static Component InputColumnNumeric(String label, State<String> state, String placeholder) {
        var input = new Input(state, getInputProps(placeholder)).onChange(value -> {
            String numeric = value == null ? "" : value.replaceAll("[^0-9]", "");
            return OnChangeResult.of(numeric, numeric);
        });
        return labeled(label, input);
    }

    /** Builds a labeled input for a decimal with any number of places. The state keeps the stored
     * form ({@code 1234.56}) and the field shows the Brazilian form ({@code 1.234,56}); the last
     * {@code ,} or {@code .} typed is the decimal separator (see {@code DecimalInputFormat}).
     * @param label       text shown above the control
     * @param state       caller-owned value in stored form
     * @param placeholder hint shown when the value is empty
     * @return a labeled decimal input
     */
    public static Component InputColumnDecimal(String label, State<String> state, String placeholder) {
        var input = new Input(state, getInputProps(placeholder))
                .onInitialize(value -> OnChangeResult.of(DecimalInputFormat.display(value), value == null ? "" : value))
                .onChange(value -> {
                    String stored = DecimalInputFormat.normalize(value);
                    return OnChangeResult.of(DecimalInputFormat.display(stored), stored);
                });
        return labeled(label, input);
    }

    /** Builds a labeled input with exactly two decimals, typed from the right like a cash register:
     * typing 3, 3, 3 shows {@code 0,03}, {@code 0,33}, {@code 3,33} and stores {@code 3.33}.
     * Suited to money and prices.
     * @param label       text shown above the control
     * @param state       caller-owned value in stored form ({@code 3.33})
     * @param placeholder hint shown when the value is empty
     * @return a labeled two-decimal input
     */
    public static Component InputColumnDecimalFixedTwo(String label, State<String> state, String placeholder) {
        return fixedDecimal(label, state, placeholder, 2);
    }

    /** Builds a labeled input with exactly three decimals, typed from the right: typing 1, 5, 0, 0
     * ends with {@code 1,500} shown and {@code 1.500} stored. Suited to weights and measures.
     * @param label       text shown above the control
     * @param state       caller-owned value in stored form ({@code 1.500})
     * @param placeholder hint shown when the value is empty
     * @return a labeled three-decimal input
     */
    public static Component InputColumnDecimalFixedThree(String label, State<String> state, String placeholder) {
        return fixedDecimal(label, state, placeholder, 3);
    }

    /** Shared builder of the fixed-decimal inputs. When the field is first shown, the state is
     * rounded half up to {@code scale} decimals for display (the state itself is not rewritten);
     * each edit takes all typed digits as an integer and moves the point {@code scale} places left.
     * A state value that is not a plain number makes the display fail with a NumberFormatException.
     * @param label       text shown above the control
     * @param state       caller-owned value in stored form
     * @param placeholder hint shown when the value is empty
     * @param scale       number of decimal places
     * @return a labeled fixed-decimal input
     */
    private static Component fixedDecimal(String label, State<String> state, String placeholder, int scale) {
        var input = new Input(state, getInputProps(placeholder))
                .onInitialize(value -> {
                    String stored = DecimalInputFormat.fixedScaleFromStored(value, scale);
                    return OnChangeResult.of(DecimalInputFormat.display(stored), stored);
                })
                .onChange(value -> {
                    String stored = DecimalInputFormat.fixedScaleFromInput(value, scale);
                    return OnChangeResult.of(DecimalInputFormat.display(stored), stored);
                });
        return labeled(label, input);
    }

    /** Builds a labeled multiline input with a 96dp minimum height; delegates to
     * {@link #TextAreaColumn(String, State, String, int)}.
     * @param label       text shown above the control
     * @param state       caller-owned text, which may contain line breaks
     * @param placeholder hint shown when the value is empty
     * @return a labeled multiline input
     */
    public static Component TextAreaColumn(String label, State<String> state, String placeholder) {
        return TextAreaColumn(label, state, placeholder, 96);
    }

    /** Builds a labeled multiline input with the default input props and a minimum height; the
     * field grows with its content above that height.
     * @param label       text shown above the control
     * @param state       caller-owned text, which may contain line breaks
     * @param placeholder hint shown when the value is empty
     * @param minHeight   minimum height of the field, in dp
     * @return a labeled multiline input
     */
    public static Component TextAreaColumn(String label, State<String> state, String placeholder, int minHeight) {
        var props = getInputProps(placeholder).minHeight(minHeight).fillWidth();
        return labeled(label, new TextAreaInput(state, props));
    }

    /** Builds a labeled, read-only Brazilian date field: it shows {@code dd/MM/yyyy}, has the
     * placeholder {@code dd/mm/aaaa} and opens the native calendar dialog on tap. Unlike the other
     * factories, the state comes before the label.
     * @param state caller-owned date; null means no date
     * @param label text shown above the control
     * @return a labeled date picker
     */
    public static Component DatePickerColumn(State<LocalDate> state, String label) {
        var props = new DatePickerProps()
                .value(state)
                .pattern("dd/MM/yyyy", new Locale("pt", "BR"))
                .placeHolder("dd/mm/aaaa")
                .editable(false);
        return labeled(label, DatePicker.localDate(state, props));
    }

    /** Builds a labeled select with the default themed border.
     * At least 220dp wide, theme colors, regular label; delegates to the seven-argument overload.
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected) {
        return SelectColumn(label, items, selected, null, null, false);
    }

    /** Builds a labeled select with the default themed border.
     * Delegates to the seven-argument overload with theme colors and a regular label.
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @param fillWidth whether the control should fill the available width
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected, boolean fillWidth) {
        return SelectColumn(label, items, selected, null, null, fillWidth);
    }

    /** Builds a labeled select with a custom background color.
     * At least 220dp wide, regular label; delegates to the seven-argument overload.
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @param bgColor background color for the select control, or null for the theme surface color
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected, String bgColor) {
        return SelectColumn(label, items, selected, bgColor, null, false);
    }

    /** Builds a labeled select with a custom background color.
     * Delegates to the seven-argument overload with the default text color and a regular label.
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @param bgColor background color for the select control, or null for the theme surface color
     * @param fillWidth whether the control should fill the available width
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected, String bgColor, boolean fillWidth) {
        return SelectColumn(label, items, selected, bgColor, null, fillWidth, false);
    }

    /** Builds a labeled select with a custom background color and optional bold label.
     * Delegates to the seven-argument overload with the default text color.
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @param bgColor background color for the select control, or null for the theme surface color
     * @param fillWidth whether the control should fill the available width
     * @param boldLabel whether the label should be rendered in bold
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected, String bgColor, boolean fillWidth, boolean boldLabel) {
        return SelectColumn(label, items, selected, bgColor, null, fillWidth, boldLabel);
    }

    /** Builds a labeled select with custom colors.
     * Delegates to the seven-argument overload with a regular label.
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @param bgColor background color for the select control, or null for the theme surface color
     * @param resourceColor text and icon color, or null for the theme default
     * @param fillWidth whether the control should fill the available width
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected, String bgColor, String resourceColor, boolean fillWidth) {
        return SelectColumn(label, items, selected, bgColor, resourceColor, fillWidth, false);
    }

    /** Builds a labeled select with custom colors and optional bold label.
     * Uses {@code themedSelectProps}; when not filling the width the select is at least 220dp
     * wide so short options do not produce a tiny control.
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @param bgColor background color for the select control, or null for the theme surface color
     * @param resourceColor text and icon color, or null for the theme default
     * @param fillWidth whether the control should fill the available width
     * @param boldLabel whether the label should be rendered in bold
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected, String bgColor, String resourceColor, boolean fillWidth, boolean boldLabel) {
        var props = themedSelectProps(fillWidth, bgColor);
        if (!fillWidth) props.minWidth(220);
        if (resourceColor != null) props.textColor(resourceColor);
        return labeled(label, new Select(selected, items, props), boldLabel);
    }

    /** Builds a labeled select with caller-provided native props.
     * No Disgust defaults are applied to the control; only the label column is added.
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @param props native select props; {@code fillWidth()} is not forced
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected, SelectProps props) {
        return labeled(label, new Select(selected, items, Objects.requireNonNull(props)));
    }

    /** Builds a notification bell with a reactive unread-count badge.
     * Delegates to the five-argument overload with the theme primary color behind a white icon
     * and no click action.
     * @param count unread notifications; the badge shows while it is greater than zero
     * @param icon bell icon, such as an application drawable
     * @return the bell with its badge
     */
    public static Component NotificationBell(ReadableState<Integer> count, Icon icon) {
        return NotificationBell(count, icon, null, "#FFFFFF", null);
    }

    /** Builds a notification bell: a 34dp circle with an 18dp icon and, at the top right, a 16dp
     * badge in the theme danger color with the count in white. The badge overlaps the circle edge
     * (the bell leaves 6dp free above and to the right) and follows {@code count}: the number
     * changes with it, and the badge hides while the value is zero, negative or {@code null}.
     * Read the theme when called, like the other factories.
     * @param count unread notifications, observed by the badge
     * @param icon bell icon, such as an application drawable
     * @param bgColor circle color, or null for the theme primary color
     * @param iconColor icon tint, or null to let the icon follow the theme
     * @param onClick action run when the bell is tapped, or null for a bell that is not clickable
     * @return the bell with its badge, clickable when {@code onClick} is given
     * @throws NullPointerException if {@code count} or {@code icon} is null
     */
    public static Component NotificationBell(ReadableState<Integer> count, Icon icon, String bgColor,
                                             String iconColor, Runnable onClick) {
        Objects.requireNonNull(count, "count");
        Objects.requireNonNull(icon, "icon");
        var theme = ThemeManager.theme();
        Component badge = new Stack().children(
                new Circle(16, new ShapeProps().bgColor(theme.colors().danger())),
                new Text(count.map(String::valueOf), new TextProps().fontSize(9).bold().textColor("#FFFFFF")));
        Component bell = new Stack().children(
                new Container(new ContainerProps().paddingTop(6).paddingRight(6)).children(
                        new Stack().children(
                                new Circle(34, new ShapeProps().bgColor(bgColor == null ? theme.colors().primary() : bgColor)),
                                icon.create(18, iconColor))))
                .childInCorner(Show.when(count.map(value -> value != null && value > 0), () -> badge),
                        Stack.Corner.TOP_RIGHT, 0);
        return onClick == null ? bell : new Clickable(bell).onClick(onClick);
    }

    /** Creates default themed border props for Android selects.
     * Same look as {@link #getInputProps(String)}: theme border color, width and medium radius
     * and 10dp padding.
     * @param fillWidth whether the control should fill the available width
     * @param bgColor explicit background color, or null to use the theme surface
     * @return configured select props
     */
    private static SelectProps themedSelectProps(boolean fillWidth, String bgColor) {
        var theme = ThemeManager.theme();
        var props = new SelectProps()
                .bgColor(bgColor == null ? theme.colors().surface() : bgColor)
                .borderColor(theme.colors().border())
                .borderWidth(theme.border().width())
                .borderRadius(theme.border().radiusMd())
                .paddingAll(10);
        if (fillWidth) props.fillWidth();
        return props;
    }

    /** Builds a labeled column with a regular-weight label; delegates to
     * {@link #labeled(String, Component, boolean)}.
     * @param label text shown above the control
     * @param field control component
     * @return a labeled column
     */
    private static Column labeled(String label, Component field) {
        return labeled(label, field, false);
    }

    /** Builds a labeled column with an optional bold label.
     * The label uses the theme small size, sits 6dp above the control, and the column fills the
     * width so the control can fill it too.
     * @param label text shown above the control
     * @param field control component
     * @param boldLabel whether the label should be rendered in bold
     * @return a labeled column
     */
    private static Column labeled(String label, Component field, boolean boldLabel) {
        var textProps = new TextProps().fontSize(smallSize());
        if (boldLabel) textProps.bold();
        return new Column(new ColumnProps().spacingOf(6).fillWidth()).children(new Text(label, textProps), field);
    }
}
