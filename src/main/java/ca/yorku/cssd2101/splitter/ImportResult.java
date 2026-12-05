package ca.yorku.cssd2101.splitter;

import java.util.List;
import java.util.Objects;

/**
 * Contains the valid and invalid rows from a bank import.
 *
 * @param goodRows the successfully parsed rows
 * @param badRows the rejected rows
 */
public record ImportResult(List<BankRow> goodRows, List<BadRow> badRows) {

    /**
     * Validates and defensively copies the good and bad row lists.
     *
     * @throws NullPointerException if either list is null or contains null
     */
    public ImportResult {
        Objects.requireNonNull(goodRows, "Good rows cannot be null");
        Objects.requireNonNull(badRows, "Bad rows cannot be null");

        goodRows = List.copyOf(goodRows);
        badRows = List.copyOf(badRows);
    }
}