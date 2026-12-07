package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MemberTest {

    @Test
    void namesThatDifferOnlyInCapitalsAreTheSameMember() {
        var liam1 = new Member("Liam");
        var liam2 = new Member("liam");

        assertEquals(liam1, liam2);
        assertEquals(liam1.hashCode(), liam2.hashCode());
    }

    @Test
    void blankOrNullNamesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Member("   "));
        assertThrows(NullPointerException.class, () -> new Member(null));
        assertThrows(IllegalArgumentException.class, () -> new Member(""));
    }

    @Test
    void surroundingSpacesAreIgnored() {
        var member = new Member("  Liam ");

        assertEquals("Liam", member.name());
        assertEquals(new Member("liam"), member);
    }

    @Test
    void namesContainingOnlyDigitsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Member("2"));
        assertThrows(IllegalArgumentException.class, () -> new Member("12345"));
    }

    @Test
    void namesContainingLettersAndDigitsAreAllowed() {
        assertEquals("Liam2", new Member("Liam2").name());
    }
}
