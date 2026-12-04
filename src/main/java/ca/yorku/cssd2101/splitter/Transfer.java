package ca.yorku.cssd2101.splitter;

import java.util.Objects;

/**
 * Represents a payment from one member to another.
 *
 * @param from the member making the payment
 * @param to the member receiving the payment
 * @param amountCents the positive payment amount in cents
 */
public record Transfer(Member from, Member to, long amountCents) {

    /**
     * Validates the members and amount of a transfer.
     *
     * @throws NullPointerException if either member is null
     * @throws IllegalArgumentException if both members are the same or the amount is not positive
     */
    public Transfer {
        Objects.requireNonNull(from, "From member cannot be null");
        Objects.requireNonNull(to, "To member cannot be null");

        if (from.equals(to)) {
            throw new IllegalArgumentException("A member cannot pay themselves");
        }

        if (amountCents <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
    }
}