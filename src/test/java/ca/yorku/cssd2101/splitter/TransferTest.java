package ca.yorku.cssd2101.splitter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TransferTest {

    @Test
    void createsValidTransfer() {
        var sara = new Member("Sara");
        var liam = new Member("Liam");

        var transfer = new Transfer(sara, liam, 1450);

        assertEquals(sara, transfer.from());
        assertEquals(liam, transfer.to());
        assertEquals(1450, transfer.amountCents());
    }

    @Test
    void rejectsSamePerson() {
        var liam = new Member("Liam");

        assertThrows(IllegalArgumentException.class,
                () -> new Transfer(liam, liam, 100));
    }

    @Test
    void rejectsSamePersonWithDifferentCapitalization() {
        var liam = new Member("Liam");
        var sameLiam = new Member("LIAM");

        assertThrows(IllegalArgumentException.class,
                () -> new Transfer(liam, sameLiam, 100));
    }

    @Test
    void rejectsZeroOrNegativeAmount() {
        var sara = new Member("Sara");
        var liam = new Member("Liam");

        assertThrows(IllegalArgumentException.class,
                () -> new Transfer(sara, liam, 0));

        assertThrows(IllegalArgumentException.class,
                () -> new Transfer(sara, liam, -100));
    }

    @Test
    void rejectsNullArguments() {
        var sara = new Member("Sara");
        var liam = new Member("Liam");

        assertThrows(NullPointerException.class,
                () -> new Transfer(null, liam, 100));

        assertThrows(NullPointerException.class,
                () -> new Transfer(sara, null, 100));
    }
}