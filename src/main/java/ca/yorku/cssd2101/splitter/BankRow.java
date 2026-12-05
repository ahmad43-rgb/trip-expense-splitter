package ca.yorku.cssd2101.splitter;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents one valid bank transaction.
 *
 * @param date the transaction date
 * @param description the transaction description
 * @param amountCents the positive transaction amount in cents
 */
public record BankRow(LocalDate date, String description, long amountCents) {

    /**
     * Validates the transaction date, description, and amount.
     *
     * @throws NullPointerException if date or description is null
     * @throws IllegalArgumentException if description is blank or amount
     * is not positive
     */
    public BankRow {
        Objects.requireNonNull(date, "Date cannot be null");
        Objects.requireNonNull(description, "Description cannot be null");

        if (description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be blank");
        }

        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}