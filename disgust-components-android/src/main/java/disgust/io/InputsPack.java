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

/** Native Android inputs grouped under the Disgust API. */
public final class InputsPack {
    private InputsPack() { }

    public static Input text(State<String> state) { return text(state, new InputProps()); }
    public static Input text(State<String> state, InputProps props) {
        return new Input(Objects.requireNonNull(state), Objects.requireNonNull(props));
    }

    public static PasswordInput password(State<String> state) { return password(state, new InputProps()); }
    public static PasswordInput password(State<String> state, InputProps props) {
        return new PasswordInput(Objects.requireNonNull(state), Objects.requireNonNull(props));
    }

    public static TextAreaInput textArea(State<String> state) { return textArea(state, new InputProps()); }
    public static TextAreaInput textArea(State<String> state, InputProps props) {
        return new TextAreaInput(Objects.requireNonNull(state), Objects.requireNonNull(props));
    }

    public static Select select(List<String> items, State<String> selected) {
        return select(items, selected, new SelectProps());
    }

    public static Select select(List<String> items, State<String> selected, SelectProps props) {
        return new Select(Objects.requireNonNull(selected), Objects.requireNonNull(items), Objects.requireNonNull(props));
    }

    public static DatePicker date(State<String> isoDate) {
        return new DatePicker(Objects.requireNonNull(isoDate));
    }

    public static DatePicker localDate(State<LocalDate> date) {
        return DatePicker.localDate(Objects.requireNonNull(date), new DatePickerProps());
    }

    public static Checkbox checkbox(String label, State<Boolean> checked) {
        return new Checkbox(Objects.requireNonNull(label), Objects.requireNonNull(checked));
    }

    public static Switch switchControl(String label, State<Boolean> selected) {
        return new Switch(label, Objects.requireNonNull(selected));
    }
}
