package disgust.io;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * String rules behind the decimal fields of {@link Pack}. Two forms are used: the stored form
 * kept in the state, with {@code .} as decimal separator and no grouping ({@code 1234.5}), and
 * the display form in Brazilian style, with {@code .} grouping thousands and {@code ,} as
 * decimal separator ({@code 1.234,5}).
 */
final class DecimalInputFormat {
    /** Static helper; not instantiable. */
    private DecimalInputFormat() { }

    /** Converts free typed text to the stored form. Characters other than digits, {@code ,} and
     * {@code .} are dropped; the last {@code ,} or {@code .} is the decimal separator and earlier
     * ones are discarded; leading zeros of the integer part are removed. A trailing separator is
     * kept so the user can go on typing decimals. Examples: {@code "1.234,56"} gives
     * {@code "1234.56"}, {@code "007"} gives {@code "7"}, {@code ",5"} gives {@code "0.5"},
     * {@code "12,"} gives {@code "12."}. A lone {@code .} is also read as the decimal separator,
     * so {@code "1.234"} gives {@code "1.234"}.
     * @param value text as typed or as currently displayed
     * @return the stored form, or an empty string for blank input
     */
    static String normalize(String value) {
        if (value == null || value.isBlank()) return "";
        String cleaned = value.replaceAll("[^0-9,.]", "");
        int separator = Math.max(cleaned.lastIndexOf(','), cleaned.lastIndexOf('.'));
        if (separator < 0) return cleaned.replaceAll("[^0-9]", "").replaceFirst("^0+(?!$)", "");
        String integer = cleaned.substring(0, separator).replaceAll("[^0-9]", "");
        String fraction = cleaned.substring(separator + 1).replaceAll("[^0-9]", "");
        return (integer.isEmpty() ? "0" : integer.replaceFirst("^0+(?!$)", "")) + "." + fraction;
    }

    /** Formats a stored value for display: groups the integer part in thousands with {@code .}
     * (counting from the right) and shows the decimal separator as {@code ,}. Examples:
     * {@code "1234567.8"} gives {@code "1.234.567,8"}, {@code "12."} gives {@code "12,"}. The
     * value is not validated or rounded.
     * @param value stored form
     * @return the display form, or an empty string for blank input
     */
    static String display(String value) {
        if (value == null || value.isBlank()) return "";
        int dot = value.indexOf('.');
        String integer = dot >= 0 ? value.substring(0, dot) : value;
        String fraction = dot >= 0 ? value.substring(dot + 1) : "";
        var grouped = new StringBuilder();
        for (int index = 0; index < integer.length(); index++) {
            if (index > 0 && (integer.length() - index) % 3 == 0) grouped.append('.');
            grouped.append(integer.charAt(index));
        }
        return dot >= 0 ? grouped + "," + fraction : grouped.toString();
    }

    /** Applies the fixed-decimals mask used for money and measures: all separators are ignored and
     * the digits fill the number from the right, so the last {@code scale} digits are always the
     * decimals. With scale 2, typing 3, 3, 3 gives {@code "0.03"}, {@code "0.33"} and
     * {@code "3.33"} (shown as {@code 3,33}); deleting a digit shifts back. Leading zeros disappear.
     * @param value displayed text after the user's edit
     * @param scale number of decimal places
     * @return the stored form with exactly {@code scale} decimals, or an empty string when no digits remain
     */
    static String fixedScaleFromInput(String value, int scale) {
        String digits = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return "";
        return new BigDecimal(digits).movePointLeft(scale).setScale(scale).toPlainString();
    }

    /** Reads a value already in the state (either {@code .} or {@code ,} as decimal separator) and
     * rounds it half up to {@code scale} decimals. Examples with scale 2: {@code "7"} gives
     * {@code "7.00"}, {@code "3,335"} gives {@code "3.34"}.
     * @param value stored value
     * @param scale number of decimal places
     * @return the stored form with exactly {@code scale} decimals, or an empty string for blank input
     * @throws NumberFormatException when the value is not a plain number, e.g. grouped {@code "1.234,5"}
     */
    static String fixedScaleFromStored(String value, int scale) {
        if (value == null || value.isBlank()) return "";
        return new BigDecimal(value.replace(',', '.')).setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }
}
