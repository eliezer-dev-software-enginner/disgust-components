package disgust.io;

/**
 * Keeps ISO date input restricted to yyyy-MM-dd while the user types. Pure string logic, without
 * JavaFX, so it can be unit tested.
 */
final class IsoDateInputFormat {
    /**
     * Static helper; not instantiable.
     */
    private IsoDateInputFormat() { }

    /**
     * Rebuilds the ISO mask from the digits typed so far: non-digits are dropped, at most eight digits
     * are kept, and a dash is inserted after the four-digit year and after the two-digit month, only
     * once the next digit exists. So {@code "2026x1"} becomes {@code "2026-1"} and
     * {@code "20a26/11b/2199"} becomes {@code "2026-11-21"} (the extra digits are cut). The result is
     * not checked as a real calendar date.
     * @param value text typed in the field; may be null
     * @return the partial or complete date text, at most ten characters
     */
    static String normalize(String value) {
        String numeric = value == null ? "" : value.replaceAll("[^0-9]", "");
        if (numeric.length() > 8) numeric = numeric.substring(0, 8);
        StringBuilder formatted = new StringBuilder(numeric);
        if (formatted.length() > 4) formatted.insert(4, '-');
        if (formatted.length() > 7) formatted.insert(7, '-');
        return formatted.toString();
    }
}
