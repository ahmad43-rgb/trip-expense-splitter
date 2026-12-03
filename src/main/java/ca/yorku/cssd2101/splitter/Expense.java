package ca.yorku.cssd2101.splitter;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Represents an expense paid by one member and split among multiple members.
 * The amount must be positive, the split must contain at least one person
 * with no duplicates, and the description must not be blank.
 *
 * @param payer the member who paid for the expense
 * @param amountCents the total expense amount in cents
 * @param description a description of the expense
 * @param splitAmong the members sharing the expense, in order; earlier members receive any leftover cents
 */
public record Expense(Member payer, long amountCents, String description, List<Member> splitAmong) {

    /**
     * Validates the expense and creates an unmodifiable copy of the split list.
     *
     * @throws NullPointerException if the payer, description, split list, or a member in the split list is null
     * @throws IllegalArgumentException if the amount is not positive, the split is empty, contains duplicates, or the description is blank
     */
    public Expense {
        Objects.requireNonNull(payer, "Payer cannot be null");
        Objects.requireNonNull(description, "Description cannot be null");
        Objects.requireNonNull(splitAmong, "Split list cannot be null");

        splitAmong = List.copyOf(splitAmong);

        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (splitAmong.isEmpty()) {
            throw new IllegalArgumentException("Split must include at least one person");
        }
        if (splitAmong.stream().distinct().count() != splitAmong.size()) {
            throw new IllegalArgumentException("Duplicate members are not allowed");
        }
        if (description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be blank");
        }
    }

    /**
     * Calculates each member's share of the expense in cents.
     * Shares follow split order, with leftover cents going one each to the first members.
     *
     * @return a map of each member to their share in cents
     */
    public Map<Member, Long> shares() {
        long base = amountCents / splitAmong.size();
        long leftover = amountCents % splitAmong.size();

        Map<Member, Long> shares = new LinkedHashMap<>();

        for (int i = 0; i < splitAmong.size(); i++) {
            Member person = splitAmong.get(i);
            long share = base + (i < leftover ? 1 : 0);
            shares.put(person, share);
        }

        return shares;
    }
}