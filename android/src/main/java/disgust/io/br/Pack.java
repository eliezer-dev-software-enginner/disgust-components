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

/** Brazilian formatted fields for native Android forms. */
public final class Pack {
    private Pack() { }

    public static Component InputColumnCep(String label, State<String> state) {
        return masked(label, state, "00000-000", 8, FormatterPack::formatCep, false);
    }

    public static Component InputColumnCpf(String label, State<String> state) {
        return masked(label, state, "000.000.000-00", 11, FormatterPack::formatCpf, false);
    }

    public static Component InputColumnCpfCnpj(String label, State<String> state) {
        return masked(label, state, "CPF ou CNPJ", 14, FormatterPack::formatCpfCnpj, true);
    }

    public static Component InputColumnCnpjAlfanumerico(String label, State<String> state) {
        return masked(label, state, "AA.AAA.AAA/AAAA-DD", 14, FormatterPack::formatCnpj, true);
    }

    public static Component InputColumnPhone(String label, State<String> state) {
        return masked(label, state, "(00) 00000-0000", 11, FormatterPack::formatPhone, false);
    }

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

    private static String clean(String value, int maxLength, boolean alphanumeric) {
        String raw = value == null ? "" : value.toUpperCase(Locale.ROOT)
                .replaceAll(alphanumeric ? "[^0-9A-Z]" : "[^0-9]", "");
        return raw.length() > maxLength ? raw.substring(0, maxLength) : raw;
    }

    private static final NumberFormat BRL = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public static Component InputColumnCurrency(String label, State<String> state) {
        return InputColumnCurrency(label, state, false);
    }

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

    private static Column labeled(String label, Component field) {
        return new Column(new ColumnProps().spacingOf(6).fillWidth()).children(
                new Text(label, new TextProps().fontSize(ThemeManager.theme().typography().small())), field
        );
    }
}
