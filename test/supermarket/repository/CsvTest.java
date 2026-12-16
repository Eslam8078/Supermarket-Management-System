package supermarket.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvTest {

    @Test
    @DisplayName("plain values survive a round trip")
    void plainRoundTrip() {
        String line = Csv.line("P1", "Rice 1kg", "40.0");
        assertEquals(List.of("P1", "Rice 1kg", "40.0"), Csv.parse(line));
    }

    @Test
    @DisplayName("a comma inside a value does not split it into two columns")
    void commaIsQuoted() {
        String line = Csv.line("P1", "Rice, basmati", "40.0");
        assertEquals(List.of("P1", "Rice, basmati", "40.0"), Csv.parse(line));
    }

    @Test
    @DisplayName("a quote inside a value is doubled and comes back as one quote")
    void quotesAreEscaped() {
        String line = Csv.line("P1", "6\" plate", "10.0");
        assertEquals(List.of("P1", "6\" plate", "10.0"), Csv.parse(line));
    }

    @Test
    @DisplayName("an empty value stays an empty column instead of vanishing")
    void emptyValuesAreKept() {
        String line = Csv.line("P1", "", "10.0");
        assertEquals(List.of("P1", "", "10.0"), Csv.parse(line));
    }

    @Test
    @DisplayName("null is written as an empty column")
    void nullBecomesEmpty() {
        assertEquals("P1,,10.0", Csv.line("P1", null, "10.0"));
    }

    @Test
    @DisplayName("a line with no commas parses to a single value")
    void singleValue() {
        assertEquals(List.of("hello"), Csv.parse("hello"));
    }

    @Test
    @DisplayName("a newline inside a value does not break parsing of the rest")
    void newlineIsQuoted() {
        String line = Csv.line("P1", "two\nlines", "10.0");
        List<String> parsed = Csv.parse(line);
        assertEquals(3, parsed.size());
        assertEquals("two\nlines", parsed.get(1));
    }
}
