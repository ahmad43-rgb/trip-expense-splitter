package ca.yorku.cssd2101.splitter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Provides formatting and parsing for monetary amounts.
 */
public final class Money {

    private Money() {
    }

    /**
     * Formats non-negative cents as a dollar amount.
     *
     * @param cents the non-negative amount in cents
     * @return the formatted dollar amount
     * @throws IllegalArgumentException if cents is negative
     */
    public static String format(long cents) {
        if (cents < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }

        return String.format(Locale.ROOT, "$%d.%02d",
                cents / 100, cents % 100);
    }

    /**
     * Parses a decimal dollar amount into cents.
     *
     * @param text the amount to parse
     * @return the amount in cents
     * @throws IllegalArgumentException if the amount is invalid
     */
    public static long parseCents(String text) {
        if (text == null || !text.trim().matches("\\d+(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException("Invalid amount");
        }

        try {
            return new BigDecimal(text.trim())
                    .setScale(2, RoundingMode.UNNECESSARY)
                    .movePointRight(2)
                    .longValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException("Invalid amount", e);
        }
    }
}
