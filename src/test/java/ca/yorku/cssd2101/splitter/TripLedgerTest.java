package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class TripLedgerTest {

    private TripLedger handExample() {
        var ledger = new TripLedger(new GreedySettlementStrategy());

        ledger.addMember("Liam");
        ledger.addMember("Brian");
        ledger.addMember("Sara");

        ledger.addExpense("Liam", 3000, "Gas",
                List.of("Liam", "Brian", "Sara"));

        ledger.addExpense("Brian", 900, "Snacks",
                List.of("Brian", "Sara"));

        return ledger;
    }

    @Test
    void addsMembers() {
        var ledger = new TripLedger(new GreedySettlementStrategy());

        ledger.addMember("Liam");

        assertEquals(List.of(new Member("Liam")), ledger.members());
    }

    @Test
    void rejectsDuplicateMembersWithoutChangingList() {
        var ledger = new TripLedger(new GreedySettlementStrategy());
        ledger.addMember("Liam");

        var original = ledger.members();

        assertThrows(IllegalArgumentException.class,
                () -> ledger.addMember("liam"));

        assertEquals(original, ledger.members());
    }

    @Test
    void addsExpensesAndUpdatesBalances() {
        var ledger = handExample();

        assertEquals(2000L, ledger.balances().get(new Member("Liam")));
        assertEquals(-550L, ledger.balances().get(new Member("Brian")));
        assertEquals(-1450L, ledger.balances().get(new Member("Sara")));
    }

    @Test
    void rejectsUnknownPayerWithoutChangingExpensesOrBalances() {
        var ledger = handExample();
        var originalExpenses = ledger.expenses();
        var originalBalances = ledger.balances();

        assertThrows(IllegalArgumentException.class,
                () -> ledger.addExpense("Unknown", 1000, "Food",
                        List.of("Liam")));

        assertEquals(originalExpenses, ledger.expenses());
        assertEquals(originalBalances, ledger.balances());
    }

    @Test
    void rejectsUnknownSplitMemberWithoutChangingExpensesOrBalances() {
        var ledger = handExample();
        var originalExpenses = ledger.expenses();
        var originalBalances = ledger.balances();

        assertThrows(IllegalArgumentException.class,
                () -> ledger.addExpense("Liam", 1000, "Food",
                        List.of("Liam", "Unknown")));

        assertEquals(originalExpenses, ledger.expenses());
        assertEquals(originalBalances, ledger.balances());
    }

    @Test
    void balancesAlwaysSumToZero() {
        var ledger = handExample();

        assertEquals(0L,
                ledger.balances().values().stream()
                        .mapToLong(Long::longValue).sum());

        ledger.finish();
        ledger.recordPayment("Sara", "Liam", 1450);

        assertEquals(0L,
                ledger.balances().values().stream()
                        .mapToLong(Long::longValue).sum());
    }

    @Test
    void createsCorrectSettlementPlan() {
        var ledger = handExample();

        assertEquals(
                List.of(
                        new Transfer(new Member("Sara"), new Member("Liam"), 1450),
                        new Transfer(new Member("Brian"), new Member("Liam"), 550)),
                ledger.settlementPlan());
    }

    @Test
    void finishChangesStatus() {
        var ledger = handExample();

        ledger.finish();

        assertEquals(TripStatus.FINISHED, ledger.status());
    }

    @Test
    void finishingTwiceIsRejected() {
        var ledger = handExample();
        ledger.finish();

        assertThrows(IllegalStateException.class, ledger::finish);
    }

    @Test
    void finishingWithNothingOwedSettlesImmediately() {
        var ledger = new TripLedger(new GreedySettlementStrategy());
        ledger.addMember("Liam");

        ledger.finish();

        assertEquals(TripStatus.SETTLED, ledger.status());
    }

    @Test
    void addingExpenseAfterFinishingReopensTrip() {
        var ledger = handExample();
        ledger.finish();

        ledger.addExpense("Liam", 300, "Lunch",
                List.of("Liam", "Brian"));

        assertEquals(TripStatus.ACTIVE, ledger.status());
    }

    @Test
    void acceptsPartialPayment() {
        var ledger = handExample();
        ledger.finish();

        ledger.recordPayment("Sara", "Liam", 500);

        assertEquals(-950L, ledger.balances().get(new Member("Sara")));
        assertEquals(1500L, ledger.balances().get(new Member("Liam")));
        assertEquals(TripStatus.FINISHED, ledger.status());
    }

    @Test
    void acceptsExactPayment() {
        var ledger = handExample();
        ledger.finish();

        assertDoesNotThrow(() ->
                ledger.recordPayment("Sara", "Liam", 1450));
    }

    @Test
    void rejectsPaymentOneCentOverAmountOwed() {
        var ledger = handExample();
        ledger.finish();

        var originalBalances = ledger.balances();

        assertThrows(IllegalArgumentException.class,
                () -> ledger.recordPayment("Sara", "Liam", 1451));

        assertEquals(originalBalances, ledger.balances());
    }

    @Test
    void rejectsPaymentWhileTripIsActive() {
        var ledger = handExample();

        assertThrows(IllegalStateException.class,
                () -> ledger.recordPayment("Sara", "Liam", 100));
    }

    @Test
    void payingEverythingChangesStatusToSettled() {
        var ledger = handExample();
        ledger.finish();

        ledger.recordPayment("Sara", "Liam", 1450);
        ledger.recordPayment("Brian", "Liam", 550);

        assertEquals(TripStatus.SETTLED, ledger.status());

        assertTrue(ledger.balances().values().stream()
                .allMatch(balance -> balance == 0L));
    }

    @Test
    void addingExpenseAfterSettlementReopensTrip() {
        var ledger = new TripLedger(new GreedySettlementStrategy());
        ledger.addMember("Liam");
        ledger.finish();

        assertEquals(TripStatus.SETTLED, ledger.status());

        ledger.addExpense("Liam", 500, "Lunch", List.of("Liam"));

        assertEquals(TripStatus.ACTIVE, ledger.status());
    }

    @Test
    void usesInjectedSettlementStrategy() {
        SettlementStrategy emptyStrategy = balances -> List.of();

        var ledger = new TripLedger(emptyStrategy);
        ledger.addMember("Liam");
        ledger.addMember("Brian");
        ledger.addExpense("Liam", 1000, "Lunch",
                List.of("Liam", "Brian"));

        assertTrue(ledger.settlementPlan().isEmpty());
    }

    @Test
    void rejectsPaymentToSomeoneNotOwedWithoutChangingState() {
        var ledger = handExample();
        ledger.finish();

        var originalBalances = ledger.balances();
        var originalPayments = ledger.payments();

        assertThrows(IllegalArgumentException.class,
                () -> ledger.recordPayment("Liam", "Sara", 100));

        assertEquals(originalBalances, ledger.balances());
        assertEquals(originalPayments, ledger.payments());
    }

    @Test
    void paymentsReturnsReadOnlyCopy() {
        var ledger = handExample();
        ledger.finish();
        ledger.recordPayment("Sara", "Liam", 500);

        assertThrows(UnsupportedOperationException.class,
                () -> ledger.payments().clear());
    }

    @Test
    void restoreRejectsExpenseWithUnknownMember() {
        var liam = new Member("Liam");
        var unknown = new Member("Unknown");

        var expenses = List.of(
                new Expense(liam, 1000, "Lunch", List.of(liam, unknown)));

        assertThrows(IllegalArgumentException.class,
                () -> TripLedger.restore(
                        new GreedySettlementStrategy(),
                        List.of(liam),
                        expenses,
                        List.of(),
                        TripStatus.ACTIVE));
    }

    @Test
    void observerIsNotifiedWhenTripFinishes() {
        var ledger = handExample();
        List<List<Transfer>> received = new ArrayList<>();

        ledger.addObserver(plan -> received.add(List.copyOf(plan)));
        ledger.finish();

        assertEquals(1, received.size());
        assertEquals(ledger.settlementPlan(), received.get(0));
    }

    @Test
    void observerIsNotifiedAgainWithNewPlanAfterReopening() {
        var ledger = handExample();
        List<List<Transfer>> received = new ArrayList<>();

        ledger.addObserver(plan -> received.add(List.copyOf(plan)));

        ledger.finish();

        var firstPlan = ledger.settlementPlan();

        ledger.addExpense("Liam", 300, "Lunch",
                List.of("Liam", "Brian"));

        ledger.finish();

        assertEquals(2, received.size());
        assertEquals(firstPlan, received.get(0));
        assertEquals(ledger.settlementPlan(), received.get(1));
        assertNotEquals(received.get(0), received.get(1));
    }

    @Test
    void failedSecondFinishDoesNotNotifyAgain() {
        var ledger = handExample();
        List<List<Transfer>> received = new ArrayList<>();

        ledger.addObserver(plan -> received.add(List.copyOf(plan)));
        ledger.finish();

        assertThrows(IllegalStateException.class, ledger::finish);

        assertEquals(1, received.size());
    }

    @Test
    void observerReceivesEmptyPlanWhenTripSettlesImmediately() {
        var ledger = new TripLedger(new GreedySettlementStrategy());
        ledger.addMember("Liam");

        List<List<Transfer>> received = new ArrayList<>();
        ledger.addObserver(plan -> received.add(List.copyOf(plan)));

        ledger.finish();

        assertEquals(1, received.size());
        assertTrue(received.get(0).isEmpty());
    }

    @Test
    void rejectsNullObserver() {
        var ledger = handExample();

        assertThrows(NullPointerException.class,
                () -> ledger.addObserver(null));
    }
}
