package ca.yorku.cssd2101.splitter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Reads and validates bank transactions from a CSV file.
 */
public class CsvBankImporter {

    private static final String HEADER = "date,description,amount";
    private static final Pattern AMOUNT_PATTERN =
            Pattern.compile("\\d+(\\.\\d{1,2})?");

    /**
     * Creates a bank CSV importer.
     */
    public CsvBankImporter() {
    }

    /**
     * Reads bank transactions and separates valid rows from invalid rows.
     *
     * @param file the CSV file path
     * @return the valid and invalid rows
     * @throws IOException if the file cannot be read or has an invalid header
     * @throws NullPointerException if file is null
     */
    public ImportResult read(Path file) throws IOException {
        Objects.requireNonNull(file, "File cannot be null");

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        if (!lines.isEmpty() && lines.get(0).startsWith("\uFEFF")) {
            lines.set(0, lines.get(0).substring(1));
        }

        if (lines.isEmpty() || !lines.get(0).equals(HEADER)) {
            throw new IOException("Invalid or missing CSV header");
        }

        List<BankRow> goodRows = new ArrayList<>();
        List<BadRow> badRows = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);

            if (line.isBlank()) {
                continue;
            }

            int firstComma = line.indexOf(',');
            int lastComma = line.lastIndexOf(',');

            if (firstComma == -1 || firstComma == lastComma) {
                badRows.add(new BadRow(
                        lineNumber, "Expected date, description, amount"));
                continue;
            }

            try {
                String dateText = line.substring(0, firstComma).trim();
                String description = line.substring(firstComma + 1, lastComma).trim();
                String amountText = line.substring(lastComma + 1).trim();

                if (description.startsWith("\"") && description.endsWith("\"")
                        && description.length() >= 2) {
                    description = description.substring(1, description.length() - 1);
                }

                LocalDate date = LocalDate.parse(dateText);

                if (!AMOUNT_PATTERN.matcher(amountText).matches()) {
                    throw new IllegalArgumentException("Invalid amount format");
                }

                String[] amountParts = amountText.split("\\.", -1);
                long dollars = Long.parseLong(amountParts[0]);
                long cents = amountParts.length == 1
                        ? 0
                        : Long.parseLong((amountParts[1] + "0").substring(0, 2));

                long amountCents = Math.addExact(
                        Math.multiplyExact(dollars, 100), cents);

                goodRows.add(new BankRow(date, description, amountCents));

            } catch (DateTimeParseException exception) {
                badRows.add(new BadRow(lineNumber, "Invalid date"));
            } catch (IllegalArgumentException | ArithmeticException exception) {
                badRows.add(new BadRow(lineNumber, exception.getMessage()));
            }
        }

        return new ImportResult(goodRows, badRows);
    }
}
