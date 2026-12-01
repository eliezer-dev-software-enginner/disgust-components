package disgust.io;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class DecimalInputFormat {
    private DecimalInputFormat() { }

    static String normalize(String value) {
        if (value == null || value.isBlank()) return "";
        String cleaned = value.replaceAll("[^0-9,.]", "");
        int separator = Math.max(cleaned.lastIndexOf(','), cleaned.lastIndexOf('.'));
        if (separator < 0) return cleaned.replaceAll("[^0-9]", "").replaceFirst("^0+(?!$)", "");
        String integer = cleaned.substring(0, separator).replaceAll("[^0-9]", "");
        String fraction = cleaned.substring(separator + 1).replaceAll("[^0-9]", "");
        return (integer.isEmpty() ? "0" : integer.replaceFirst("^0+(?!$)", "")) + "." + fraction;
    }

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

    static String fixedScaleFromInput(String value, int scale) {
        String digits = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return "";
        return new BigDecimal(digits).movePointLeft(scale).setScale(scale).toPlainString();
    }

    static String fixedScaleFromStored(String value, int scale) {
        if (value == null || value.isBlank()) return "";
        return new BigDecimal(value.replace(',', '.')).setScale(scale, RoundingMode.HALF_UP).toPlainString();
    }
}
