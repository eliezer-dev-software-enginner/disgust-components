package disgust.io;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IsoDateInputFormatTest {
    @Test void rejectsLettersAndFormatsAnIsoDate() {
        assertEquals("2026-11-21", IsoDateInputFormat.normalize("20a26/11b/2199"));
        assertEquals("2026-1", IsoDateInputFormat.normalize("2026x1"));
        assertEquals("", IsoDateInputFormat.normalize(null));
    }
}
