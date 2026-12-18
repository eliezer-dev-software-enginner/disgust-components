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
import megalodonte.components.DatePicker;
import megalodonte.components.Select;
import megalodonte.components.Text;
import megalodonte.components.inputs.Input;
import megalodonte.components.inputs.OnChangeResult;
import megalodonte.components.inputs.TextAreaInput;
import megalodonte.components.layout_components.Column;
import megalodonte.components.layout_components.Row;
import megalodonte.props.ColumnProps;
import megalodonte.props.DatePickerProps;
import megalodonte.props.InputProps;
import megalodonte.props.SelectProps;
import megalodonte.props.TextProps;

/** Declarative Disgust compositions sized for native Android layouts. */
public final class Pack {
    private Pack() { }

    private static int bodySize() { return ThemeManager.theme().typography().body(); }
    private static int smallSize() { return ThemeManager.theme().typography().small(); }

    public static Row TextWithDetails(String label, Object value) {
        return new Row().children(
                new Text(label, new TextProps().fontSize(bodySize()).bold()),
                new Text(value == null ? "" : value.toString(), new TextProps().fontSize(bodySize()))
        );
    }

    public static Column TextColumn(String label, String value) {
        return new Column(new ColumnProps().spacingOf(4)).children(
                new Text(label, new TextProps().fontSize(bodySize()).bold()),
                new Text(value == null ? "" : value, new TextProps().fontSize(bodySize()))
        );
    }

    public static Row TextWithValue(String label, ReadableState<String> value) {
        return new Row().children(
                new Text(label, new TextProps().fontSize(bodySize()).bold()),
                new Text(Objects.requireNonNull(value), new TextProps().fontSize(bodySize()))
        );
    }

    public static Text FormTitle(String title) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().title()).bold());
    }

    public static Text FormTitle(String title, String color) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().title()).bold().textColor(color));
    }

    public static Text FormSubtitle(String title) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().subtitle()));
    }

    public static Text FormSubtitle(String title, String color) {
        return new Text(title, new TextProps().fontSize(ThemeManager.theme().typography().subtitle()).textColor(color));
    }

    /** Creates the default bordered Android input props with a visible placeholder.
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
     * @param label text shown above the control
     * @param state caller-owned editable value
     * @param placeholder hint shown when the value is empty
     * @return a labeled input
     */
    public static Column InputColumn(String label, State<String> state, String placeholder) {
        return InputColumn(label, state, placeholder, false, null, null, true);
    }

    /** Builds a labeled input.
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
     * @param state caller-owned search text
     * @param placeholder hint shown when the value is empty
     * @return a full-width search input whose keyboard shows the search action
     */
    public static Input SearchInput(State<String> state, String placeholder) {
        return SearchInput(state, placeholder, null, AndroidIcon.SEARCH);
    }

    /** Builds a search input with a custom icon, such as an application drawable.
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
     * @param label text shown above the control
     * @param state caller-owned search text
     * @param placeholder hint shown when the value is empty
     * @return a labeled search input
     */
    public static Column SearchInputColumn(String label, State<String> state, String placeholder) {
        return SearchInputColumn(label, state, placeholder, null, false, AndroidIcon.SEARCH);
    }

    /** Builds a labeled search input with a custom background and optional bold label.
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

    public static Component InputColumnNumeric(String label, State<String> state, String placeholder) {
        var input = new Input(state, getInputProps(placeholder)).onChange(value -> {
            String numeric = value == null ? "" : value.replaceAll("[^0-9]", "");
            return OnChangeResult.of(numeric, numeric);
        });
        return labeled(label, input);
    }

    public static Component InputColumnDecimal(String label, State<String> state, String placeholder) {
        var input = new Input(state, getInputProps(placeholder))
                .onInitialize(value -> OnChangeResult.of(DecimalInputFormat.display(value), value == null ? "" : value))
                .onChange(value -> {
                    String stored = DecimalInputFormat.normalize(value);
                    return OnChangeResult.of(DecimalInputFormat.display(stored), stored);
                });
        return labeled(label, input);
    }

    public static Component InputColumnDecimalFixedTwo(String label, State<String> state, String placeholder) {
        return fixedDecimal(label, state, placeholder, 2);
    }

    public static Component InputColumnDecimalFixedThree(String label, State<String> state, String placeholder) {
        return fixedDecimal(label, state, placeholder, 3);
    }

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

    public static Component TextAreaColumn(String label, State<String> state, String placeholder) {
        return TextAreaColumn(label, state, placeholder, 96);
    }

    public static Component TextAreaColumn(String label, State<String> state, String placeholder, int minHeight) {
        var props = getInputProps(placeholder).minHeight(minHeight).fillWidth();
        return labeled(label, new TextAreaInput(state, props));
    }

    public static Component DatePickerColumn(State<LocalDate> state, String label) {
        var props = new DatePickerProps()
                .value(state)
                .pattern("dd/MM/yyyy", new Locale("pt", "BR"))
                .placeHolder("dd/mm/aaaa")
                .editable(false);
        return labeled(label, DatePicker.localDate(state, props));
    }

    /** Builds a labeled select with the default themed border.
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected) {
        return SelectColumn(label, items, selected, null, null, false);
    }

    /** Builds a labeled select with the default themed border.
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
     * @param label text shown above the control
     * @param items available choices
     * @param selected caller-owned selected value
     * @param props native select props; {@code fillWidth()} is not forced
     * @return a labeled select
     */
    public static Component SelectColumn(String label, List<String> items, State<String> selected, SelectProps props) {
        return labeled(label, new Select(selected, items, Objects.requireNonNull(props)));
    }

    /** Creates default themed border props for Android selects.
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

    private static Column labeled(String label, Component field) {
        return labeled(label, field, false);
    }

    /** Builds a labeled column with an optional bold label.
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
