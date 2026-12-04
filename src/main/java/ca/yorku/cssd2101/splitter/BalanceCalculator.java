package ca.yorku.cssd2101.splitter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Calculates each member's overall balance from expenses and payments.
 * Positive balances mean money is owed to the member, negative balances mean they owe money, and all balances sum to zero.
 */
public class BalanceCalculator {

    /**
     * Creates a balance calculator.
     */
    public BalanceCalculator() {
    }

    /**
     * Calculates the balances for all members based on the given expenses.
     *
     * @param members the members whose balances should be calculated
     * @param expenses the expenses to calculate balances from
     * @return a map of each member to their overall balance in cents
     * @throws NullPointerException if members or expenses is null
     * @throws IllegalArgumentException if an expense references a member not in the members list
     */
    public Map<Member, Long> balances(List<Member> members, List<Expense> expenses) {
        return balances(members, expenses, List.of());
    }

    /**
     * Calculates the balances for all members based on expenses and payments.
     *
     * @param members the members whose balances should be calculated
     * @param expenses the expenses to calculate balances from
     * @param payments the payments made between members
     * @return a map of each member to their overall balance in cents
     * @throws NullPointerException if any argument is null
     * @throws IllegalArgumentException if an expense or payment references an unknown member
     */
    public Map<Member, Long> balances(
            List<Member> members,
            List<Expense> expenses,
            List<Transfer> payments) {

        Objects.requireNonNull(members, "Members cannot be null");
        Objects.requireNonNull(expenses, "Expenses cannot be null");
        Objects.requireNonNull(payments, "Payments cannot be null");

        Map<Member, Long> balances = new LinkedHashMap<>();

        for (Member member : members) {
            balances.put(member, 0L);
        }

        for (Expense expense : expenses) {
            requireKnown(balances, expense.payer());
            balances.merge(expense.payer(), expense.amountCents(), Long::sum);

            for (var entry : expense.shares().entrySet()) {
                requireKnown(balances, entry.getKey());
                balances.merge(entry.getKey(), -entry.getValue(), Long::sum);
            }
        }

        for (Transfer payment : payments) {
            requireKnown(balances, payment.from());
            requireKnown(balances, payment.to());

            balances.merge(payment.from(), payment.amountCents(), Long::sum);
            balances.merge(payment.to(), -payment.amountCents(), Long::sum);
        }

        return balances;
    }

    private void requireKnown(Map<Member, Long> balances, Member member) {
        if (!balances.containsKey(member)) {
            throw new IllegalArgumentException("Unknown member: " + member.name());
        }
    }
}