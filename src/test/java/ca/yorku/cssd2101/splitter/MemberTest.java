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
}