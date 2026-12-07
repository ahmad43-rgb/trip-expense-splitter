package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Locale;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void formatsCents() {
        assertEquals("$14.50", Money.format(1450));
        assertEquals("$0.05", Money.format(5));
        assertEquals("$0.00", Money.format(0));
        assertEquals("$1.00", Money.format(100));
        assertEquals("$2000.00", Money.format(200000));
    }

    @Test
    void parsesAmounts() {
        assertEquals(4000, Money.parseCents("40"));
        assertEquals(4050, Money.parseCents("40.5"));
        assertEquals(4005, Money.parseCents("40.05"));
    }

    @Test
    void rejectsInvalidAmounts() {
        assertThrows(IllegalArgumentException.class,
                () -> Money.parseCents("40.123"));
        assertThrows(IllegalArgumentException.class,
                () -> Money.parseCents("-5"));
        assertThrows(IllegalArgumentException.class,
                () -> Money.parseCents("abc"));
        assertThrows(IllegalArgumentException.class,
                () -> Money.parseCents(""));
        assertThrows(IllegalArgumentException.class,
                () -> Money.parseCents("   "));
    }

    @Test
    void formatsCorrectlyRegardlessOfLocale() {
        Locale original = Locale.getDefault();

        try {
            Locale.setDefault(Locale.GERMANY);
            assertEquals("$14.50", Money.format(1450));
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void rejectsNegativeFormattingAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> Money.format(-1450));
    }
}
