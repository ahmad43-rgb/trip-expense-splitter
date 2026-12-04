package ca.yorku.cssd2101.splitter;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GreedySettlementStrategyTest {

    @Test
    void settlesHandExample() {
        var balances = new LinkedHashMap<Member, Long>();
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var sara = new Member("Sara");

        balances.put(liam, 2000L);
        balances.put(brian, -550L);
        balances.put(sara, -1450L);

        var strategy = new GreedySettlementStrategy();

        var transfers = strategy.settle(balances);

        assertEquals(List.of(
                new Transfer(sara, liam, 1450),
                new Transfer(brian, liam, 550)
        ), transfers);
    }

    @Test
    void netsOpposingBalancesIntoOneTransfer() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var balances = new LinkedHashMap<Member, Long>();

        balances.put(liam, 2000L);
        balances.put(brian, -2000L);

        var transfers = new GreedySettlementStrategy().settle(balances);

        assertEquals(List.of(new Transfer(brian, liam, 2000)), transfers);
    }

    @Test
    void returnsEmptyListWhenEveryoneIsSettled() {
        var balances = new LinkedHashMap<Member, Long>();
        balances.put(new Member("Liam"), 0L);
        balances.put(new Member("Brian"), 0L);

        assertTrue(new GreedySettlementStrategy().settle(balances).isEmpty());
    }

    @Test
    void applyingTransfersClearsAllBalances() {
        var liam = new Member("Liam");
        var brian = new Member("Brian");
        var sara = new Member("Sara");

        var balances = new LinkedHashMap<Member, Long>();
        balances.put(liam, 2000L);
        balances.put(brian, -550L);
        balances.put(sara, -1450L);

        var transfers = new GreedySettlementStrategy().settle(balances);

        for (var transfer : transfers) {
            balances.merge(transfer.from(), transfer.amountCents(), Long::sum);
            balances.merge(transfer.to(), -transfer.amountCents(), Long::sum);
        }

        assertTrue(balances.values().stream().allMatch(balance -> balance == 0));
    }

    @Test
    void usesAtMostNMinusOneTransfers() {
        var balances = new LinkedHashMap<Member, Long>();
        balances.put(new Member("A"), 100L);
        balances.put(new Member("B"), 200L);
        balances.put(new Member("C"), -150L);
        balances.put(new Member("D"), -150L);

        var transfers = new GreedySettlementStrategy().settle(balances);

        assertTrue(transfers.size() <= 3);
    }

    @Test
    void rejectsBalancesThatDoNotSumToZero() {
        var balances = new LinkedHashMap<Member, Long>();
        balances.put(new Member("Liam"), 100L);
        balances.put(new Member("Brian"), -50L);

        assertThrows(IllegalArgumentException.class,
                () -> new GreedySettlementStrategy().settle(balances));
    }

    @Test
    void doesNotChangeCallersMap() {
        var balances = new LinkedHashMap<Member, Long>();
        balances.put(new Member("Liam"), 2000L);
        balances.put(new Member("Brian"), -2000L);
        var original = new LinkedHashMap<>(balances);

        new GreedySettlementStrategy().settle(balances);

        assertEquals(original, balances);
    }

    @Test
    void rejectsNullBalances() {
        assertThrows(NullPointerException.class,
                () -> new GreedySettlementStrategy().settle(null));
    }

    @Test
    void resolvesTiesByMapOrder() {
        var balances = new LinkedHashMap<Member, Long>();
        var creditorFirst = new Member("A");
        var creditorSecond = new Member("B");
        var debtorFirst = new Member("C");
        var debtorSecond = new Member("D");

        balances.put(creditorFirst, 100L);
        balances.put(creditorSecond, 100L);
        balances.put(debtorFirst, -100L);
        balances.put(debtorSecond, -100L);

        var transfers = new GreedySettlementStrategy().settle(balances);

        assertEquals(List.of(
                new Transfer(debtorFirst, creditorFirst, 100),
                new Transfer(debtorSecond, creditorSecond, 100)
        ), transfers);
    }
}