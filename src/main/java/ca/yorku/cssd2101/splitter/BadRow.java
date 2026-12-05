package ca.yorku.cssd2101.splitter;

import java.util.Objects;

/**
 * Represents an invalid CSV row and why it was rejected.
 *
 * @param lineNumber the line number in the file
 * @param reason the reason the row was rejected
 */
public record BadRow(int lineNumber, String reason) {

    /**
     * Validates the rejected row's line number and reason.
     *
     * @throws NullPointerException if reason is null
     * @throws IllegalArgumentException if line number is not positive
     * or reason is blank
     */
    public BadRow {
        Objects.requireNonNull(reason, "Reason cannot be null");

        if (lineNumber < 1) {
            throw new IllegalArgumentException("Line number must be positive");
        }

        if (reason.isBlank()) {
            throw new IllegalArgumentException("Reason cannot be blank");
        }
    }
}
