package disgust.io;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import megalodonte.base.state.State;
import megalodonte.base.state.ReadableState;
import megalodonte.components.Checkbox;
import megalodonte.components.DatePicker;
import megalodonte.components.RadioGroup;
import megalodonte.components.Select;
import megalodonte.components.Slider;
import megalodonte.components.Switch;
import megalodonte.components.inputs.Input;
import megalodonte.components.inputs.PasswordInput;
import megalodonte.components.inputs.TextAreaInput;
import megalodonte.props.InputProps;

/**
 * Native input entry points for Disgust applications.
 *
 * <p>The returned objects are Megalodonte components backed by JavaFX controls;
 * this pack only gives the native input family one cohesive Disgust API. Unlike the
 * {@code Pack} form factories, nothing is wrapped in a labeled column and no theme sizes are
 * applied: the caller places the control and passes its own props. Every factory rejects null
 * states and props up front, naming the argument in the exception, so a missing binding fails
 * where the control is created rather than on the first edit.</p>
 */
public final class InputsPack {

    /**
     * Static factory; not instantiable.
     */
    private InputsPack() {}

    /**
     * Creates a single-line text field with default props.
     * @param state caller-owned text, updated on every keystroke
     * @return the input
     * @throws NullPointerException when {@code state} is null
     */
    public static Input text(State<String> state) {
        return text(state, new InputProps());
    }

    /**
     * Creates a single-line text field.
     * @param state caller-owned text, updated on every keystroke
     * @param props size, placeholder and style of the field
     * @return the input
     * @throws NullPointerException when {@code state} or {@code props} is null
     */
    public static Input text(State<String> state, InputProps props) {
        return new Input(Objects.requireNonNull(state, "state"),
                Objects.requireNonNull(props, "props"));
    }

    /**
     * Creates a masked password field with default props.
     * @param state caller-owned secret text
     * @return the password input
     * @throws NullPointerException when {@code state} is null
     */
    public static PasswordInput password(State<String> state) {
        return password(state, new InputProps());
    }

    /**
     * Creates a masked password field.
     * @param state caller-owned secret text
     * @param props size, placeholder and style of the field
     * @return the password input
     * @throws NullPointerException when {@code state} or {@code props} is null
     */
    public static PasswordInput password(State<String> state, InputProps props) {
        return new PasswordInput(Objects.requireNonNull(state, "state"),
                Objects.requireNonNull(props, "props"));
    }

    /**
     * Creates a multi-line text area with default props.
     * @param state caller-owned text
     * @return the text area
     * @throws NullPointerException when {@code state} is null
     */
    public static TextAreaInput textArea(State<String> state) {
        return textArea(state, new InputProps());
    }

    /**
     * Creates a multi-line text area.
     * @param state caller-owned text
     * @param props size, placeholder and style of the area
     * @return the text area
     * @throws NullPointerException when {@code state} or {@code props} is null
     */
    public static TextAreaInput textArea(State<String> state, InputProps props) {
        return new TextAreaInput(Objects.requireNonNull(state, "state"),
                Objects.requireNonNull(props, "props"));
    }

    /**
     * Creates a drop-down over a fixed set of choices. Items are shown through {@code toString()}
     * unless the caller sets a display function on the returned select.
     * @param <T> item type
     * @param items available choices
     * @param selected caller-owned selected item
     * @return the select
     * @throws NullPointerException when {@code items} or {@code selected} is null
     */
    public static <T> Select<T> select(Iterable<T> items, State<T> selected) {
        return new Select<T>()
                .items(Objects.requireNonNull(items, "items"))
                .value(Objects.requireNonNull(selected, "selected"));
    }

    /**
     * Creates a drop-down whose choices follow a list state, so replacing the list updates the options.
     * @param <T> item type
     * @param items state holding the choices
     * @param selected caller-owned selected item
     * @return the select
     * @throws NullPointerException when {@code items} or {@code selected} is null
     */
    public static <T> Select<T> select(ReadableState<List<T>> items, State<T> selected) {
        return new Select<T>()
                .items(Objects.requireNonNull(items, "items"))
                .value(Objects.requireNonNull(selected, "selected"));
    }

    /**
     * Creates a date picker with the framework defaults (no Brazilian pattern; see
     * {@code Pack.DatePickerColumn} for the {@code dd/MM/yyyy} variant).
     * @param state caller-owned selected date
     * @return the date picker
     * @throws NullPointerException when {@code state} is null
     */
    public static DatePicker date(State<LocalDate> state) {
        return new DatePicker(Objects.requireNonNull(state, "state"));
    }

    /**
     * Creates a checkbox with a text label.
     * @param label text shown next to the box
     * @param checked caller-owned checked flag
     * @return the checkbox
     * @throws NullPointerException when {@code checked} is null
     */
    public static Checkbox checkbox(String label, State<Boolean> checked) {
        return new Checkbox(label, Objects.requireNonNull(checked, "checked"));
    }

    /**
     * Creates an on/off switch. It is named {@code switchControl} because {@code switch} is a Java
     * keyword.
     * @param accessibleLabel name read by screen readers, since the switch has no visible text
     * @param selected caller-owned on/off flag
     * @return the switch
     * @throws NullPointerException when {@code selected} is null
     */
    public static Switch switchControl(String accessibleLabel, State<Boolean> selected) {
        return new Switch(accessibleLabel, Objects.requireNonNull(selected, "selected"));
    }

    /**
     * Creates one choice for {@link #radioGroup(String, List, State)}.
     * @param value value stored in the selected state when this choice is picked
     * @param label text shown next to the radio button
     * @return the option
     */
    public static RadioGroup.Option option(String value, String label) {
        return new RadioGroup.Option(value, label);
    }

    /**
     * Creates a group of mutually exclusive radio buttons bound to the value of the chosen option.
     * @param accessibleLabel name of the group read by screen readers
     * @param options choices, in display order; build them with {@link #option(String, String)}
     * @param selected caller-owned value of the chosen option
     * @return the radio group
     * @throws NullPointerException when {@code options} or {@code selected} is null
     */
    public static RadioGroup radioGroup(String accessibleLabel,
                                        List<RadioGroup.Option> options,
                                        State<String> selected) {
        return new RadioGroup(accessibleLabel, Objects.requireNonNull(options, "options"),
                Objects.requireNonNull(selected, "selected"));
    }

    /**
     * Creates a horizontal slider bound to a numeric state.
     * @param min smallest selectable value
     * @param max largest selectable value
     * @param value caller-owned current value
     * @return the slider
     * @throws NullPointerException when {@code value} is null
     */
    public static Slider slider(double min, double max, State<Double> value) {
        return new Slider(min, max, Objects.requireNonNull(value, "value"));
    }
}
