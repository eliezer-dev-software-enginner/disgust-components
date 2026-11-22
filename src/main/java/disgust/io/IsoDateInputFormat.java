package disgust.io;

/** Keeps ISO date input restricted to yyyy-MM-dd while the user types. */
final class IsoDateInputFormat {
    private IsoDateInputFormat() { }

    static String normalize(String value) {
        String numeric = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (numeric.length() > 8) numeric = numeric.substring(0, 8);
        StringBuilder formatted = new StringBuilder(numeric);
        if (formatted.length() > 4) formatted.insert(4, '-');
        if (formatted.length() > 7) formatted.insert(7, '-');
        return formatted.toString();
    }
}
