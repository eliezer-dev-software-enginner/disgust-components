package disgust.io.br;

import javafx.scene.paint.Color;
import megalodonte.base.components.Component;
import megalodonte.base.state.State;
import megalodonte.base.theme.ThemeManager;
import megalodonte.components.Text;
import megalodonte.components.inputs.OnChangeResult;
import megalodonte.components.layout_components.Column;
import megalodonte.components.inputs.Input;
import megalodonte.props.TextProps;
import megalodonte.props.InputProps;
import disgust.icons.Feather;

import pack.utilities.FormatterPack;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Input variants with Brazilian (pt-BR) masks and formatting: CPF, CNPJ, CEP, phone and currency.
 * <p>Each field separates what the user sees from what the model stores: the display text carries
 * the mask ({@code "123.456.789-01"}) while the state receives only the significant characters
 * ({@code "12345678901"}), ready for validation and persistence. When the field is bound, the
 * current state value is formatted for display. The masks come from
 * {@code pack.utilities.FormatterPack}; if that utility also becomes part of Disgust, move it into
 * this module, otherwise the consuming application must provide it on the module path.</p>
 */
public final class Pack {

    /**
     * Static factory; not instantiable.
     */
    private Pack() {}

    /**
     * Starts from the generic {@code disgust.io.Pack} input props (placeholder and theme small font) and
     * fixes the width, so BR fields match the other form fields.
     * @param placeholder hint showing the expected mask
     * @param width field width in pixels
     * @return new props, owned by the caller
     */
    private static InputProps getInputProps(String placeholder, int width) {
        return disgust.io.Pack.getInputProps(placeholder).width(width);
    }

    /**
     * Builds a labeled CEP (postal code) field with the mask {@code 00000-000}. Only digits are kept,
     * at most eight; the dash appears after the fifth digit, so typing {@code 01310100} shows
     * {@code 01310-100} and stores {@code "01310100"}. The field is {@code Pack.FORM_FIELD_WIDTH} (220px) wide under a theme-small label. The mask is
     * rebuilt on every keystroke and the caret is kept at the end, since inserting separators would
     * otherwise move it.
     * @param label text shown above the field
     * @param inputState caller-owned CEP digits
     * @return a Column with the label and the field
     */
    public static Component InputColumnCep(String label, State<String> inputState) {
        var inputProps = getInputProps("00000-000", disgust.io.Pack.FORM_FIELD_WIDTH);

        var input = new Input(inputState, inputProps)
                .onInitialize(value -> OnChangeResult.of(FormatterPack.formatCep(value), value))
                .onChange(value -> {
                    String numeric = value.replaceAll("[^0-9]", "");
                    if (numeric.length() > 8) numeric = numeric.substring(0, 8);
                    return OnChangeResult.of(FormatterPack.formatCep(numeric), numeric);
                })
                .lockCursorToEnd();

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Builds a labeled CPF field with the mask {@code 000.000.000-00}. Only digits are kept, at most
     * eleven, and the separators appear as the digits arrive ({@code 1234} shows {@code 123.4}). The
     * check digits are not validated. The field is {@code Pack.FORM_FIELD_WIDTH} (220px) wide under a theme-small label. The mask is
     * rebuilt on every keystroke and the caret is kept at the end, since inserting separators would
     * otherwise move it.
     * @param label text shown above the field
     * @param inputState caller-owned CPF digits
     * @return a Column with the label and the field
     */
    public static Component InputColumnCpf(String label, State<String> inputState) {
        var inputProps = getInputProps("000.000.000-00", disgust.io.Pack.FORM_FIELD_WIDTH);

        var input = new Input(inputState, inputProps)
                .onInitialize(value -> OnChangeResult.of(FormatterPack.formatCpf(value), value))
                .onChange(value -> {
                    String numeric = value.replaceAll("[^0-9]", "");
                    if (numeric.length() > 11) numeric = numeric.substring(0, 11);
                    return OnChangeResult.of(FormatterPack.formatCpf(numeric), numeric);
                })
                .lockCursorToEnd();

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Builds one field that accepts a CPF (11 digits) or an alphanumeric CNPJ (14 characters). Input is
     * upper-cased and reduced to letters and digits, at most 14. Up to 11 characters the CPF mask is
     * shown; from the 12th on, the CNPJ mask {@code AA.AAA.AAA/AAAA-DD}, so the separators move when
     * the value crosses that length. The state keeps the unmasked characters. Because the CPF mask
     * only shows digits, a letter typed in the first 11 positions is stored but not displayed until the
     * value passes 11 characters. The field is {@code Pack.FORM_FIELD_WIDTH} (220px) wide under a theme-small label. The mask is
     * rebuilt on every keystroke and the caret is kept at the end, since inserting separators would
     * otherwise move it.
     * @param label text shown above the field
     * @param inputState caller-owned document characters, without punctuation
     * @return a Column with the label and the field
     */
    public static Component InputColumnCpfCnpj(String label, State<String> inputState) {
        var input = new Input(inputState, getInputProps("CPF ou CNPJ", disgust.io.Pack.FORM_FIELD_WIDTH))
                .onInitialize(value -> {
                    String raw = value == null ? "" : value.toUpperCase().replaceAll("[^0-9A-Z]", "");
                    return OnChangeResult.of(formatCpfCnpj(raw), raw);
                })
                .onChange(value -> {
                    String raw = value.toUpperCase().replaceAll("[^0-9A-Z]", "");
                    if (raw.length() > 14) raw = raw.substring(0, 14);
                    return OnChangeResult.of(formatCpfCnpj(raw), raw);
                })
                .lockCursorToEnd();
        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Applies the CPF mask up to 11 characters and the CNPJ mask beyond that, as described in
     * {@link #InputColumnCpfCnpj(String, State)}.
     * @param raw unmasked document characters
     * @return the masked text, or an empty string when there is nothing to show
     */
    private static String formatCpfCnpj(String raw) {
        return FormatterPack.formatCpfCnpj(raw);
    }

    /**
     * Builds a labeled CNPJ field that accepts the alphanumeric format: the first twelve positions may
     * hold letters or digits and the last two are the check digits ({@code AA.AAA.AAA/AAAA-DD}). Input is
     * upper-cased, reduced to letters and digits and limited to 14 characters; the content is not
     * validated. The field is {@code Pack.FORM_FIELD_WIDTH} (220px) wide under a theme-small label. The mask is
     * rebuilt on every keystroke and the caret is kept at the end, since inserting separators would
     * otherwise move it.
     * @param label text shown above the field
     * @param inputState caller-owned CNPJ characters, without punctuation
     * @return a Column with the label and the field
     */
    public static Component InputColumnCnpjAlfanumerico(String label, State<String> inputState) {
        var inputProps = getInputProps("AA.AAA.AAA/AAAA-DD", disgust.io.Pack.FORM_FIELD_WIDTH);

        var input = new Input(inputState, inputProps)
                .onInitialize(value -> OnChangeResult.of(FormatterPack.formatCnpj(value), value))
                .onChange(value -> {
                    String raw = value.toUpperCase().replaceAll("[^0-9A-Z]", "");
                    if (raw.length() > 14) raw = raw.substring(0, 14);
                    return OnChangeResult.of(FormatterPack.formatCnpj(raw), raw);
                })
                .lockCursorToEnd();

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Builds a labeled phone field with area code. Only digits are kept, at most eleven. The dash is
     * placed once the local number has six digits: up to eight local digits it follows the landline
     * form {@code (00) 0000-0000}, with nine the mobile form {@code (00) 00000-0000}, because the final
     * length is unknown while typing. The field is {@code Pack.FORM_FIELD_WIDTH} (220px) wide under a theme-small label. The mask is
     * rebuilt on every keystroke and the caret is kept at the end, since inserting separators would
     * otherwise move it.
     * @param label text shown above the field
     * @param inputState caller-owned phone digits, area code included
     * @return a Column with the label and the field
     */
    public static Component InputColumnPhone(String label, State<String> inputState) {
        var inputProps = getInputProps("(00) 00000-0000", disgust.io.Pack.FORM_FIELD_WIDTH);

        var input = new Input(inputState, inputProps)
                .onInitialize(value -> OnChangeResult.of(FormatterPack.formatPhone(value), value))
                .onChange(value -> {
                    String numeric = value.replaceAll("[^0-9]", "");
                    if (numeric.length() > 11) numeric = numeric.substring(0, 11);
                    return OnChangeResult.of(FormatterPack.formatPhone(numeric), numeric);
                })
                .lockCursorToEnd();

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Brazilian real formatter ({@code R$ 1.234,56}). {@code NumberFormat} is not thread-safe; it is
     * only used from the JavaFX thread, inside input handlers.
     */
    private static final NumberFormat BRL = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    /**
     * Builds a labeled money field in reais. The state holds the amount in centavos as digits and the
     * field shows it formatted, filling from the right: typing {@code 1}, {@code 2}, {@code 3} shows
     * {@code R$ 0,01}, {@code R$ 0,12}, {@code R$ 1,23} and stores {@code "123"}. Clearing the field
     * shows {@code R$ 0,00} and stores {@code "0"}. A green dollar icon sits on the left; when disabled,
     * a red slash icon replaces it and the field cannot be edited. A stored value that is not only
     * digits is shown as is.
     * @param label text shown above the field
     * @param inputState caller-owned amount in centavos; must not be null
     * @param disableInput when true the field is read-only
     * @return a Column with the label and the field
     * @throws NullPointerException when the state is null when the field is bound or is later set to
     * null from outside the field
     */
    public static Component InputColumnCurrency(String label, State<String> inputState, boolean disableInput) {
        var fonticon = Feather.DOLLAR_SIGN.create(15, Color.web("green"));
        var inputProps = getInputProps("R$ 0,00", disgust.io.Pack.FORM_FIELD_WIDTH);
        if (disableInput) {
            fonticon = Feather.SLASH.create(13,Color.web("red"));
            inputProps.disable();
        }

        // inputState armazena valores brutos (em centavos), campo exibe formato BRL
        var input = new Input(inputState, inputProps)
                .onInitialize(value -> {
                    if (value.matches("\\d+")) {
                        BigDecimal realValue = new BigDecimal(value).movePointLeft(2);
                        return OnChangeResult.of(BRL.format(realValue), value);
                    }
                    return OnChangeResult.of(value, value);
                })
                .onChange(value -> {
                    String numeric = value.replaceAll("[^0-9]", "");
                    if (numeric.isEmpty()) return OnChangeResult.of("R$ 0,00", "0");
                    BigDecimal realValue = new BigDecimal(numeric).movePointLeft(2);
                    return OnChangeResult.of(BRL.format(realValue), numeric);
                })
                .lockCursorToEnd()
                .left(fonticon.getJavaFxNode());

        return new Column()
                .c_child(new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())))
                .c_child(input);
    }

    /**
     * Builds an editable money field; see {@link #InputColumnCurrency(String, State, boolean)}.
     * @param label text shown above the field
     * @param inputState caller-owned amount in centavos
     * @return a Column with the label and the field
     */
    public static Component InputColumnCurrency(String label, State<String> inputState) {
        return InputColumnCurrency(label, inputState, false);
    }
}
