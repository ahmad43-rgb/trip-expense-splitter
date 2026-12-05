package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CsvBankImporterTest {

    @TempDir
    Path folder;

    private final CsvBankImporter importer = new CsvBankImporter();

    private Path createFile(String content) throws IOException {
        Path file = folder.resolve("bank.csv");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    @Test
    void readsValidRowsCorrectly() throws IOException {
        Path file = createFile("""
                date,description,amount
                2026-11-20,UNIQLO,40.00
                2026-11-21,GROCERY STORE,55
                """);

        ImportResult result = importer.read(file);

        assertEquals(2, result.goodRows().size());
        assertEquals(0, result.badRows().size());
        assertEquals(4000, result.goodRows().get(0).amountCents());
        assertEquals("UNIQLO", result.goodRows().get(0).description());
    }

    @Test
    void handlesCommasInsideDescriptions() throws IOException {
        Path file = createFile("""
                date,description,amount
                2026-11-20,"Joe's Diner, NYC",62.50
                """);

        ImportResult result = importer.read(file);

        assertEquals("Joe's Diner, NYC",
                result.goodRows().get(0).description());
        assertEquals(6250, result.goodRows().get(0).amountCents());
    }

    @Test
    void parsesDifferentAmountFormats() throws IOException {
        Path file = createFile("""
                date,description,amount
                2026-11-20,First,40
                2026-11-21,Second,40.5
                2026-11-22,Third,40.05
                """);

        ImportResult result = importer.read(file);

        assertEquals(List.of(4000L, 4050L, 4005L),
                result.goodRows().stream()
                        .map(BankRow::amountCents)
                        .toList());
    }

    @Test
    void collectsInvalidAmountsWithLineNumbers() throws IOException {
        Path file = createFile("""
                date,description,amount
                2026-11-20,First,40.123
                2026-11-21,Second,-5.00
                2026-11-22,Third,abc
                2026-11-23,Fourth,0.00
                """);

        ImportResult result = importer.read(file);

        assertEquals(0, result.goodRows().size());
        assertEquals(List.of(2, 3, 4, 5),
                result.badRows().stream()
                        .map(BadRow::lineNumber)
                        .toList());
    }

    @Test
    void collectsInvalidDates() throws IOException {
        Path file = createFile("""
                date,description,amount
                2026-13-40,Bad date,20.00
                """);

        ImportResult result = importer.read(file);

        assertEquals(1, result.badRows().size());
        assertEquals(2, result.badRows().get(0).lineNumber());
        assertEquals("Invalid date", result.badRows().get(0).reason());
    }

    @Test
    void keepsGoodRowsAndCollectsBadRowsInMixedFile() throws IOException {
        Path file = createFile("""
                date,description,amount
                2026-11-20,UNIQLO,40.00
                2026-13-40,BAD DATE,20
                2026-11-21,DINNER,62.50
                2026-11-22,BAD AMOUNT,-5.00
                """);

        ImportResult result = importer.read(file);

        assertEquals(2, result.goodRows().size());
        assertEquals(2, result.badRows().size());
        assertEquals(3, result.badRows().get(0).lineNumber());
        assertEquals(5, result.badRows().get(1).lineNumber());
        assertTrue(result.badRows().get(0).reason().contains("date"));
    }

    @Test
    void missingFileThrowsIOException() {
        Path file = folder.resolve("missing.csv");

        assertThrows(IOException.class, () -> importer.read(file));
    }

    @Test
    void wrongHeaderThrowsIOException() throws IOException {
        Path file = createFile("""
                transaction,date,amount
                2026-11-20,Lunch,20
                """);

        assertThrows(IOException.class, () -> importer.read(file));
    }

    @Test
    void emptyFileThrowsIOException() throws IOException {
        Path file = createFile("");

        assertThrows(IOException.class, () -> importer.read(file));
    }

    @Test
    void skipsBlankLines() throws IOException {
        Path file = createFile("""
                date,description,amount

                2026-11-20,Lunch,20

                """);

        ImportResult result = importer.read(file);

        assertEquals(1, result.goodRows().size());
        assertEquals(0, result.badRows().size());
    }

    @Test
    void handlesUtf8BomInHeader() throws IOException {
        Path file = createFile(
                "\uFEFFdate,description,amount\n"
                        + "2026-11-20,Lunch,20.00\n");

        ImportResult result = importer.read(file);

        assertEquals(1, result.goodRows().size());
        assertEquals(2000, result.goodRows().get(0).amountCents());
    }

    @Test
    void collectsRowWithOneCommaAsBadRow() throws IOException {
        Path file = createFile("""
            date,description,amount
            2026-11-20,Lunch
            """);

        ImportResult result = importer.read(file);

        assertEquals(1, result.badRows().size());
        assertEquals(2, result.badRows().get(0).lineNumber());
        assertEquals("Expected date, description, amount",
                result.badRows().get(0).reason());
    }
}
