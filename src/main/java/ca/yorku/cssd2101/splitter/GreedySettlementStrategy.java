package ca.yorku.cssd2101.splitter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Settles member balances using a greedy strategy that matches debtors with creditors.
 */
public class GreedySettlementStrategy implements SettlementStrategy {

    /**
     * Creates a greedy settlement strategy.
     */
    public GreedySettlementStrategy() {
    }

    /**
     * Creates transfers that settle all member balances.
     *
     * @param balances the member balances to settle
     * @return the transfers needed to settle all balances
     * @throws NullPointerException if balances is null
     * @throws IllegalArgumentException if balances do not sum to zero
     * @throws ArithmeticException if a balance calculation overflows
     */
    @Override
    public List<Transfer> settle(Map<Member, Long> balances) {
        Objects.requireNonNull(balances, "Balances cannot be null");

        Map<Member, Long> remaining = new LinkedHashMap<>(balances);
        long total = 0;

        for (long balance : remaining.values()) {
            total = Math.addExact(total, balance);
        }

        if (total != 0) {
            throw new IllegalArgumentException("Balances must sum to zero");
        }

        List<Transfer> transfers = new ArrayList<>();

        while (true) {
            Member debtor = null;
            Member creditor = null;
            long biggestDebt = 0;
            long biggestCredit = 0;

            for (var entry : remaining.entrySet()) {
                long balance = entry.getValue();

                if (balance < biggestDebt) {
                    biggestDebt = balance;
                    debtor = entry.getKey();
                }

                if (balance > biggestCredit) {
                    biggestCredit = balance;
                    creditor = entry.getKey();
                }
            }

            if (debtor == null || creditor == null) {
                break;
            }

            long amount = Math.min(-biggestDebt, biggestCredit);
            transfers.add(new Transfer(debtor, creditor, amount));

            remaining.put(debtor, biggestDebt + amount);
            remaining.put(creditor, biggestCredit - amount);
        }

        return List.copyOf(transfers);
    }
}