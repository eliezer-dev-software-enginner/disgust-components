package disgust.io;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import megalodonte.base.state.State;
import megalodonte.components.Checkbox;
import megalodonte.components.DatePicker;
import megalodonte.components.Select;
import megalodonte.components.Switch;
import megalodonte.components.inputs.Input;
import megalodonte.components.inputs.PasswordInput;
import megalodonte.components.inputs.TextAreaInput;
import megalodonte.props.DatePickerProps;
import megalodonte.props.InputProps;
import megalodonte.props.SelectProps;

/**
 * Native Android inputs grouped under the Disgust API.
 * <p>These factories return the bare Megalodonte components with the props given (or the
 * library defaults, without the Disgust border and spacing). For the themed, labeled form
 * fields use {@link Pack}. Each single-argument overload delegates to the overload that takes
 * props, passing new default props. All arguments except a Switch label are required.</p>
 */
public final class InputsPack {
    /** Static factory; not instantiable. */
    private InputsPack() { }

    /** Creates a single-line text input with default props; delegates to {@link #text(State, InputProps)}.
     * @param state caller-owned text, updated on every keystroke
     * @return a native text input
     * @throws NullPointerException when {@code state} is null
     */
    public static Input text(State<String> state) { return text(state, new InputProps()); }
    /** Creates a single-line text input.
     * @param state caller-owned text, updated on every keystroke
     * @param props native input props (size, colors, variant, keyboard action)
     * @return a native text input
     * @throws NullPointerException when an argument is null
     */
    public static Input text(State<String> state, InputProps props) {
        return new Input(Objects.requireNonNull(state), Objects.requireNonNull(props));
    }

    /** Creates a password input with default props; delegates to {@link #password(State, InputProps)}.
     * @param state caller-owned secret text
     * @return an input whose characters are masked by the platform
     * @throws NullPointerException when {@code state} is null
     */
    public static PasswordInput password(State<String> state) { return password(state, new InputProps()); }
    /** Creates a password input; the Android field uses the password input type, so the typed
     * characters are masked.
     * @param state caller-owned secret text
     * @param props native input props
     * @return a masked input
     * @throws NullPointerException when an argument is null
     */
    public static PasswordInput password(State<String> state, InputProps props) {
        return new PasswordInput(Objects.requireNonNull(state), Objects.requireNonNull(props));
    }

    /** Creates a multiline input with default props; delegates to {@link #textArea(State, InputProps)}.
     * @param state caller-owned text, which may contain line breaks
     * @return a multiline input
     * @throws NullPointerException when {@code state} is null
     */
    public static TextAreaInput textArea(State<String> state) { return textArea(state, new InputProps()); }
    /** Creates a multiline input. Enter inserts a new line; without a height or min/max height
     * the Android bridge gives it 120dp so it does not collapse to one line.
     * @param state caller-owned text, which may contain line breaks
     * @param props native input props
     * @return a multiline input
     * @throws NullPointerException when an argument is null
     */
    public static TextAreaInput textArea(State<String> state, InputProps props) {
        return new TextAreaInput(Objects.requireNonNull(state), Objects.requireNonNull(props));
    }

    /** Creates a dropdown with default props; delegates to {@link #select(List, State, SelectProps)}.
     * @param items    options in display order
     * @param selected caller-owned selected option
     * @return a native select
     * @throws NullPointerException when an argument is null
     */
    public static Select select(List<String> items, State<String> selected) {
        return select(items, selected, new SelectProps());
    }

    /** Creates a dropdown, rendered as a Spinner (or a filtering text field when the props make it
     * searchable). Selecting an option writes it to {@code selected}; setting {@code selected} to an
     * option moves the selection.
     * @param items    options in display order
     * @param selected caller-owned selected option
     * @param props    native select props
     * @return a native select
     * @throws NullPointerException when an argument is null
     */
    public static Select select(List<String> items, State<String> selected, SelectProps props) {
        return new Select(Objects.requireNonNull(selected), Objects.requireNonNull(items), Objects.requireNonNull(props));
    }

    /** Creates a date picker bound to an ISO text state ({@code yyyy-MM-dd}, e.g. {@code 2026-12-18}),
     * shown in ISO format with default props.
     * @param isoDate caller-owned date as ISO text; empty or null means no date
     * @return a native date picker
     * @throws NullPointerException when {@code isoDate} is null
     */
    public static DatePicker date(State<String> isoDate) {
        return new DatePicker(Objects.requireNonNull(isoDate));
    }

    /** Creates a date picker bound to a {@link LocalDate} state, with default props.
     * @param date caller-owned date; null means no date
     * @return a native date picker kept in sync with {@code date}
     * @throws NullPointerException when {@code date} is null
     */
    public static DatePicker localDate(State<LocalDate> date) {
        return DatePicker.localDate(Objects.requireNonNull(date), new DatePickerProps());
    }

    /** Creates a labeled checkbox.
     * @param label   text shown beside the box
     * @param checked caller-owned checked flag; null is shown as unchecked
     * @return a native checkbox
     * @throws NullPointerException when an argument is null
     */
    public static Checkbox checkbox(String label, State<Boolean> checked) {
        return new Checkbox(Objects.requireNonNull(label), Objects.requireNonNull(checked));
    }

    /** Creates an on/off switch (Material switch on Android). Named {@code switchControl} because
     * {@code switch} is a Java keyword.
     * @param label    text shown beside the switch and announced by screen readers; may be null
     * @param selected caller-owned on/off flag; null is shown as off
     * @return a native switch
     * @throws NullPointerException when {@code selected} is null
     */
    public static Switch switchControl(String label, State<Boolean> selected) {
        return new Switch(label, Objects.requireNonNull(selected));
    }
}
