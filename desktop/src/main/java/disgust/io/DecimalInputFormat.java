package disgust.io;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pure pt-BR decimal display conversion; the stored value keeps a dot separator.
 * <p>Two representations are involved: the <em>stored</em> value, kept in the input state and
 * parsable by {@code new BigDecimal(value)} ({@code "1234.5"}), and the <em>display</em> value,
 * shown with pt-BR separators ({@code "1.234,5"}). The methods have no JavaFX dependency so the
 * masks can be unit tested.</p>
 */
final class DecimalInputFormat {
    /**
     * Static helper; not instantiable.
     */
    private DecimalInputFormat() {}

    /**
     * Converts free pt-BR typing into the stored form. The comma is the decimal separator and dots are
     * thousands separators, so dots are removed: {@code "1.234,5"} becomes {@code "1234.5"} and
     * {@code "1.5"} becomes {@code "15"}. Characters other than digits, comma and dot are discarded,
     * leading zeros of the integer part are removed but one zero is kept ({@code "007"} becomes
     * {@code "7"}, {@code ",5"} becomes {@code "0.5"}), and digits after a second comma join the
     * fraction. A trailing comma is kept as a trailing dot ({@code "12,"} becomes {@code "12."}) so the
     * user can go on typing the decimals.
     * @param value text typed in the field; may be null
     * @return the stored form, or an empty string for null or blank input
     */
    static String normalize(String value) {
        if (value == null || value.isBlank()) return "";
        String cleaned = value.replaceAll("[^0-9,.]", "");
        int comma = cleaned.indexOf(',');
        if (comma >= 0) {
            String integer = cleaned.substring(0, comma).replaceAll("[^0-9]", "");
            String fraction = cleaned.substring(comma + 1).replaceAll("[^0-9]", "");
            return (integer.isEmpty() ? "0" : integer.replaceFirst("^0+(?!$)", "")) + "." + fraction;
        }
        return cleaned.replaceAll("[^0-9]", "").replaceFirst("^0+(?!$)", "");
    }

    /**
     * Formats a stored value for display: the integer part is grouped by thousands with dots, counting
     * from the right, and the decimal dot becomes a comma ({@code "1234567.5"} shows as
     * {@code "1.234.567,5"}). The fraction is copied unchanged and no rounding is applied.
     * @param value stored form produced by {@link #normalize(String)} or a fixed-scale method
     * @return the display form, or an empty string for null or blank input
     */
    static String display(String value) {
        if (value == null || value.isBlank()) return "";
        int dot = value.indexOf('.');
        String integer = dot >= 0 ? value.substring(0, dot) : value;
        String fraction = dot >= 0 ? value.substring(dot + 1) : "";
        StringBuilder grouped = new StringBuilder();
        for (int i = 0; i < integer.length(); i++) {
            if (i > 0 && (integer.length() - i) % 3 == 0) grouped.append('.');
            grouped.append(integer.charAt(i));
        }
        return dot >= 0 ? grouped + "," + fraction : grouped.toString();
    }

    /**
     * Shortcut for {@link #fixedScaleFromInput(String, int)} with two decimal places.
     * @param value text typed in the field
     * @return the stored value with two decimals, e.g. {@code "3.33"} for {@code "333"}
     */
    static String fixedTwoFromInput(String value) {
        return fixedScaleFromInput(value, 2);
    }

    /**
     * Reads typed text as a number with a fixed count of decimals, filled from the right like a cash
     * register: only digits are kept and the last {@code scale} of them become the fraction. With scale
     * 2, {@code "333"} becomes {@code "3.33"}, {@code "3"} becomes {@code "0.03"} and the display
     * text {@code "3,334"} (after typing one more digit) becomes {@code "33.34"}.
     * @param value text typed in the field, including any separators already displayed
     * @param scale number of decimal places
     * @return the stored value with exactly {@code scale} decimals, or an empty string when there are no
     * digits or the value is null
     */
    static String fixedScaleFromInput(String value, int scale) {
        if (value == null) return "";
        String digits = value.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return "";
        return new BigDecimal(digits).movePointLeft(scale).setScale(scale).toPlainString();
    }

    /**
     * Shortcut for {@link #fixedScaleFromStored(String, int)} with two decimal places.
     * @param value stored or loaded value
     * @return the value with two decimals, e.g. {@code "3.30"} for {@code "3.3"}
     */
    static String fixedTwoFromStored(String value) {
        return fixedScaleFromStored(value, 2);
    }

    /**
     * Adjusts a value loaded from the model to the field's fixed scale, rounding half-up:
     * with scale 2, {@code "3.3"} becomes {@code "3.30"} and {@code "2.345"} becomes {@code "2.35"}.
     * A comma is accepted as the decimal separator ({@code "1,5"} becomes {@code "1.50"}), but thousands
     * separators are not.
     * @param value stored or loaded value
     * @param scale number of decimal places
     * @return the value with exactly {@code scale} decimals, or an empty string for null or blank input
     * @throws NumberFormatException when the value is not a plain decimal number
     */
    static String fixedScaleFromStored(String value, int scale) {
        if (value == null || value.isBlank()) return "";
        return new BigDecimal(value.replace(',', '.')).setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }

}
