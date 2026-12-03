package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

class BalanceCalculatorTest {

    @Test
    void balancesFromExpensesSumToZero() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var sara = new Member("Sara");

        var expenses = List.of(
                new Expense(liam, 3000, "Gas", List.of(liam, brian, sara)),
                new Expense(brian, 900, "Snacks", List.of(brian, sara))
        );

        var calculator = new BalanceCalculator();
        var balances = calculator.balances(
                List.of(liam, brian, sara), expenses
        );

        assertEquals(2000L, balances.get(liam));
        assertEquals(-550L, balances.get(brian));
        assertEquals(-1450L, balances.get(sara));

        assertEquals(0L, balances.values().stream()
                .mapToLong(Long::longValue).sum());
    }

    @Test
    void memberWithNoExpensesHasZeroBalance() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var kim = new Member("Kim");

        var expenses = List.of(
                new Expense(liam, 1000, "Lunch", List.of(liam, brian))
        );

        var calculator = new BalanceCalculator();
        var balances = calculator.balances(
                List.of(liam, brian, kim), expenses
        );

        assertEquals(0L, balances.get(kim));
        assertEquals(3, balances.size());
    }

    @Test
    void expenseWithUnknownMemberIsRejected() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var sara = new Member("Sara");

        var expenses = List.of(
                new Expense(sara, 600, "Coffee", List.of(sara, liam))
        );

        var calculator = new BalanceCalculator();

        assertThrows(IllegalArgumentException.class, () ->
                calculator.balances(List.of(liam, brian), expenses)
        );
    }

    @Test
    void nullArgumentsAreRejected() {
        var liam = new Member("Liam");
        var expenses = List.of(
                new Expense(liam, 1000, "Lunch", List.of(liam))
        );
        var members = List.of(liam);

        var calculator = new BalanceCalculator();

        assertThrows(NullPointerException.class, () ->
                calculator.balances(null, expenses)
        );

        assertThrows(NullPointerException.class, () ->
                calculator.balances(members, null)
        );
    }
}