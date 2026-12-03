package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ExpenseTest {

    @Test
    void evenSplitGivesEqualShares() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var sara = new Member("Sara");

        var expense = new Expense(liam, 3000, "Gas", List.of(liam, brian, sara));
        Map<Member, Long> shares = expense.shares();

        assertEquals(3, shares.size());
        assertEquals(1000L, shares.get(liam));
        assertEquals(1000L, shares.get(brian));
        assertEquals(1000L, shares.get(sara));
    }

    @Test
    void leftoverCentsGoOneEachToTheFirstPeople() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var sara = new Member("Sara");

        var expense = new Expense(liam, 1001, "Dinner", List.of(liam, brian, sara));
        Map<Member, Long> shares = expense.shares();

        assertEquals(334L, shares.get(liam));
        assertEquals(334L, shares.get(brian));
        assertEquals(333L, shares.get(sara));

        assertEquals(1001L, shares.values().stream().mapToLong(Long::longValue).sum());
    }

    @Test
    void smallestAmountAndSinglePersonSplit() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var sara = new Member("Sara");

        var smallExpense = new Expense(liam, 1, "Snack", List.of(liam, brian));
        Map<Member, Long> smallShares = smallExpense.shares();

        assertEquals(1L, smallShares.get(liam));
        assertEquals(0L, smallShares.get(brian));

        var singleExpense = new Expense(sara, 500, "Snacks", List.of(sara));
        Map<Member, Long> singleShares = singleExpense.shares();

        assertEquals(500L, singleShares.get(sara));
    }

    @Test
    void zeroOrNegativeAmountIsRejected() {
        var liam = new Member("Liam");

        assertThrows(IllegalArgumentException.class,
                () -> new Expense(liam, 0, "Gas", List.of(liam)));

        assertThrows(IllegalArgumentException.class,
                () -> new Expense(liam, -500, "Gas", List.of(liam)));
    }

    @Test
    void emptySplitIsRejected() {
        var liam = new Member("Liam");

        assertThrows(IllegalArgumentException.class,
                () -> new Expense(liam, 1000, "Gas", List.of()));
    }

    @Test
    void duplicateMemberInSplitIsRejected() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var duplicateLiam = new Member("liam");

        assertThrows(IllegalArgumentException.class,
                () -> new Expense(liam, 1000, "Gas",
                        List.of(liam, brian, duplicateLiam)));
    }

    @Test
    void blankDescriptionIsRejected() {
        var liam = new Member("Liam");

        assertThrows(IllegalArgumentException.class,
                () -> new Expense(liam, 1000, "   ", List.of(liam)));
    }

    @Test
    void nullArgumentsAreRejected() {
        var liam = new Member("Liam");

        assertThrows(NullPointerException.class,
                () -> new Expense(null, 1000, "Gas", List.of(liam)));

        assertThrows(NullPointerException.class,
                () -> new Expense(liam, 1000, null, List.of(liam)));

        assertThrows(NullPointerException.class,
                () -> new Expense(liam, 1000, "Gas", null));
    }

    @Test
    void changingTheOriginalListDoesNotChangeTheExpense() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var sara = new Member("Sara");

        var originalList = new ArrayList<>(List.of(liam, brian));
        var expense = new Expense(liam, 1000, "Gas", originalList);

        originalList.add(sara);

        assertEquals(2, expense.splitAmong().size());
    }
}