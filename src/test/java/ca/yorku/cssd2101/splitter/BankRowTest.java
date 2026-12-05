package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class BankRowTest {

    @Test
    void rejectsNullDate() {
        assertThrows(NullPointerException.class,
                () -> new BankRow(null, "Lunch", 1000));
    }

    @Test
    void rejectsNullDescription() {
        assertThrows(NullPointerException.class,
                () -> new BankRow(LocalDate.parse("2026-11-20"), null, 1000));
    }

    @Test
    void rejectsBlankDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> new BankRow(LocalDate.parse("2026-11-20"), " ", 1000));
    }

    @Test
    void rejectsZeroAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new BankRow(LocalDate.parse("2026-11-20"), "Lunch", 0));
    }

    @Test
    void rejectsNegativeAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new BankRow(LocalDate.parse("2026-11-20"), "Lunch", -100));
    }
}
