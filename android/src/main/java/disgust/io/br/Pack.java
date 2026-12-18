package disgust.io.br;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Text;
import megalodonte.components.inputs.Input;
import megalodonte.components.inputs.OnChangeResult;
import megalodonte.components.layout_components.Column;
import megalodonte.props.ColumnProps;
import megalodonte.props.InputProps;
import megalodonte.props.TextProps;
import pack.utilities.FormatterPack;

/**
 * Brazilian formatted fields for native Android forms.
 * <p>Each factory returns a full-width Column with a small label above an input styled like
 * {@code disgust.io.Pack.getInputProps}. The masked fields keep only the raw characters in the
 * state (digits, or digits and upper-case letters) and show them formatted by
 * {@code pack.utilities.FormatterPack}; extra characters beyond the document length are
 * dropped. The currency field stores integer cents.</p>
 */
public final class Pack {
    /** Static factory; not instantiable. */
    private Pack() { }

    /** Builds a labeled CEP (postal code) field: typing {@code 01310100} shows {@code 01310-100}
     * and stores {@code 01310100}; at most 8 digits.
     * @param label text shown above the control
     * @param state caller-owned raw digits
     * @return a labeled masked input
     */
    public static Component InputColumnCep(String label, State<String> state) {
        return masked(label, state, "00000-000", 8, FormatterPack::formatCep, false);
    }

    /** Builds a labeled CPF field: typing {@code 12345678901} shows {@code 123.456.789-01} and
     * stores the 11 digits. Check digits are not validated.
     * @param label text shown above the control
     * @param state caller-owned raw digits
     * @return a labeled masked input
     */
    public static Component InputColumnCpf(String label, State<String> state) {
        return masked(label, state, "000.000.000-00", 11, FormatterPack::formatCpf, false);
    }

    /** Builds a labeled field that accepts a CPF or a CNPJ: up to 11 characters it is formatted as a
     * CPF, from the 12th on as a CNPJ ({@code 12.345.678/0001-95}). Letters are accepted (upper-cased)
     * for the alphanumeric CNPJ, up to 14 characters. Check digits are not validated.
     * @param label text shown above the control
     * @param state caller-owned raw characters
     * @return a labeled masked input
     */
    public static Component InputColumnCpfCnpj(String label, State<String> state) {
        return masked(label, state, "CPF ou CNPJ", 14, FormatterPack::formatCpfCnpj, true);
    }

    /** Builds a labeled field for the alphanumeric CNPJ, where the first 12 characters may be
     * letters and the last 2 are check digits ({@code AA.AAA.AAA/AAAA-DD}). Letters are upper-cased
     * and the state keeps up to 14 characters without punctuation. Numeric CNPJs are accepted too.
     * @param label text shown above the control
     * @param state caller-owned raw characters
     * @return a labeled masked input
     */
    public static Component InputColumnCnpjAlfanumerico(String label, State<String> state) {
        return masked(label, state, "AA.AAA.AAA/AAAA-DD", 14, FormatterPack::formatCnpj, true);
    }

    /** Builds a labeled phone field with area code: typing {@code 11987654321} shows
     * {@code (11) 98765-4321} and stores the digits; at most 11 digits (mobile numbers).
     * @param label text shown above the control
     * @param state caller-owned raw digits
     * @return a labeled masked input
     */
    public static Component InputColumnPhone(String label, State<String> state) {
        return masked(label, state, "(00) 00000-0000", 11, FormatterPack::formatPhone, false);
    }

    /** Shared builder of the masked fields. Both when the field is first shown and on every edit,
     * the text is reduced to raw characters (see {@link #clean}), formatted for display, and the
     * raw value is what the state receives.
     * @param label        text shown above the control
     * @param state        caller-owned raw value
     * @param placeholder  hint shown when the value is empty, usually the mask itself
     * @param maxLength    maximum number of raw characters kept
     * @param formatter    function that formats the raw value for display
     * @param alphanumeric whether letters are kept in addition to digits
     * @return a labeled masked input
     */
    private static Component masked(String label, State<String> state, String placeholder, int maxLength,
                                    java.util.function.Function<String, String> formatter, boolean alphanumeric) {
        var input = new Input(state, props(placeholder))
                .onInitialize(value -> {
                    String raw = clean(value, maxLength, alphanumeric);
                    return OnChangeResult.of(formatter.apply(raw), raw);
                })
                .onChange(value -> {
                    String raw = clean(value, maxLength, alphanumeric);
                    return OnChangeResult.of(formatter.apply(raw), raw);
                });
        return labeled(label, input);
    }

    /** Reduces text to the raw characters of a document: upper-cases it, keeps digits (and letters
     * when {@code alphanumeric}) and cuts it to {@code maxLength}. Example for a CPF:
     * {@code "123.456.789-01x"} gives {@code "12345678901"}.
     * @param value        displayed or stored text; null counts as empty
     * @param maxLength    maximum number of characters kept
     * @param alphanumeric whether letters A-Z are kept
     * @return the raw value
     */
    private static String clean(String value, int maxLength, boolean alphanumeric) {
        String raw = value == null ? "" : value.toUpperCase(Locale.ROOT)
                .replaceAll(alphanumeric ? "[^0-9A-Z]" : "[^0-9]", "");
        return raw.length() > maxLength ? raw.substring(0, maxLength) : raw;
    }

    /** Brazilian Real currency format, e.g. {@code R$ 1.234,56} (the JDK puts a non-breaking space after {@code R$}). */
    private static final NumberFormat BRL = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    /** Builds an enabled labeled currency field; delegates to
     * {@link #InputColumnCurrency(String, State, boolean)}.
     * @param label text shown above the control
     * @param state caller-owned amount in integer cents
     * @return a labeled currency input
     */
    public static Component InputColumnCurrency(String label, State<String> state) {
        return InputColumnCurrency(label, state, false);
    }

    /** Builds a labeled currency field typed from the right like a cash register. The state holds
     * the amount in integer cents as digits: typing 3, 3, 3 shows {@code R$ 0,03}, {@code R$ 0,33},
     * {@code R$ 3,33} and stores {@code 333}; clearing the field stores {@code 0}. When the field is
     * first shown, every non-digit of the state is dropped and the rest read as cents, so a state
     * of {@code 12.50} shows {@code R$ 12,50} but {@code 12.5} shows {@code R$ 1,25}.
     * @param label    text shown above the control
     * @param state    caller-owned amount in integer cents
     * @param disabled whether editing is unavailable
     * @return a labeled currency input
     */
    public static Component InputColumnCurrency(String label, State<String> state, boolean disabled) {
        var inputProps = props("R$ 0,00");
        if (disabled) inputProps.disable();
        var input = new Input(state, inputProps)
                .onInitialize(value -> currency(value, value))
                .onChange(value -> {
                    String cents = value == null ? "" : value.replaceAll("[^0-9]", "");
                    return currency(cents, cents.isEmpty() ? "0" : cents);
                });
        return labeled(label, input);
    }

    /** Formats cents as Real for display and chooses the state value.
     * @param value  text whose digits are the amount in cents ({@code 1250} is {@code R$ 12,50})
     * @param stored value for the state; null or empty becomes {@code "0"}
     * @return the display text and the state value
     */
    private static OnChangeResult currency(String value, String stored) {
        String cents = value == null ? "" : value.replaceAll("[^0-9]", "");
        BigDecimal amount = cents.isEmpty() ? BigDecimal.ZERO : new BigDecimal(cents).movePointLeft(2);
        return OnChangeResult.of(BRL.format(amount), stored == null || stored.isEmpty() ? "0" : stored);
    }

    /** Creates the default bordered Android input props for a Brazilian masked field.
     * @param placeholder hint shown at rest and when the value is empty
     * @return configured input props
     */
    private static InputProps props(String placeholder) {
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

    /** Builds a full-width column with a small label 6dp above the control.
     * @param label text shown above the control
     * @param field control component
     * @return a labeled column
     */
    private static Column labeled(String label, Component field) {
        return new Column(new ColumnProps().spacingOf(6).fillWidth()).children(
                new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())), field
        );
    }
}
