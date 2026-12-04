package ca.yorku.cssd2101.splitter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Manages the members, expenses, payments, and settlement status of a trip.
 */
public class TripLedger {

    private final List<Member> members = new ArrayList<>();
    private final List<Expense> expenses = new ArrayList<>();
    private final List<Transfer> payments = new ArrayList<>();
    private final BalanceCalculator calculator = new BalanceCalculator();
    private final SettlementStrategy strategy;
    private TripStatus status = TripStatus.ACTIVE;

    /**
     * Creates a trip ledger with the given settlement strategy.
     *
     * @param strategy the strategy used to calculate settlement plans
     * @throws NullPointerException if strategy is null
     */
    public TripLedger(SettlementStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "Strategy cannot be null");
    }

    /**
     * Adds a member to the trip.
     *
     * @param name the member's name
     * @throws IllegalArgumentException if the name is blank or the member already exists
     * @throws NullPointerException if name is null
     */
    public void addMember(String name) {
        Member member = new Member(name);

        if (members.contains(member)) {
            throw new IllegalArgumentException("Member already exists: " + name);
        }

        members.add(member);
    }

    /**
     * Adds an expense to the trip.
     *
     * @param payer the name of the member who paid
     * @param cents the expense amount in cents
     * @param description the expense description
     * @param splitAmong the names of members sharing the expense
     * @throws IllegalArgumentException if a member is unknown or the expense is invalid
     * @throws NullPointerException if any argument is null
     */
    public void addExpense(
            String payer,
            long cents,
            String description,
            List<String> splitAmong) {

        Member expensePayer = findMember(payer);
        Objects.requireNonNull(description, "Description cannot be null");
        Objects.requireNonNull(splitAmong, "Split cannot be null");

        List<Member> participants = new ArrayList<>();

        for (String name : splitAmong) {
            participants.add(findMember(name));
        }

        Expense expense = new Expense(expensePayer, cents, description, participants);

        expenses.add(expense);
        status = TripStatus.ACTIVE;
    }

    /**
     * Records a payment between two members.
     *
     * Payments are allowed only when the trip is finished. The payment
     * cannot exceed the amount on the from-to transfer in the current
     * settlement plan.
     *
     * @param from the member making the payment
     * @param to the member receiving the payment
     * @param cents the payment amount in cents
     * @throws IllegalStateException if the trip is not finished
     * @throws IllegalArgumentException if either member is unknown, the payment
     *         is invalid, the members are the same, or the payment exceeds
     *         the current settlement-plan transfer amount
     */
    public void recordPayment(String from, String to, long cents) {
        if (status != TripStatus.FINISHED) {
            throw new IllegalStateException("Trip must be finished before recording payments");
        }

        Member payer = findMember(from);
        Member receiver = findMember(to);
        Transfer payment = new Transfer(payer, receiver, cents);

        long owed = settlementPlan().stream()
                .filter(transfer -> transfer.from().equals(payer)
                        && transfer.to().equals(receiver))
                .mapToLong(Transfer::amountCents)
                .findFirst()
                .orElse(0L);

        if (cents > owed) {
            throw new IllegalArgumentException("Payment exceeds the amount owed");
        }

        List<Transfer> updatedPayments = new ArrayList<>(payments);
        updatedPayments.add(payment);

        Map<Member, Long> updatedBalances =
                calculator.balances(members, expenses, updatedPayments);

        payments.add(payment);

        if (updatedBalances.values().stream().allMatch(balance -> balance == 0L)) {
            status = TripStatus.SETTLED;
        }
    }

    /**
     * Calculates the current balances.
     *
     * @return each member's balance in cents
     */
    public Map<Member, Long> balances() {
        return calculator.balances(members, expenses, payments);
    }

    /**
     * Calculates the current settlement plan.
     *
     * @return the transfers needed to settle all balances
     */
    public List<Transfer> settlementPlan() {
        return strategy.settle(balances());
    }

    /**
     * Finishes the trip.
     *
     * @throws IllegalStateException if the trip is not active
     */
    public void finish() {
        if (status != TripStatus.ACTIVE) {
            throw new IllegalStateException("Trip is not active");
        }

        boolean settled = balances().values().stream()
                .allMatch(balance -> balance == 0L);

        status = settled ? TripStatus.SETTLED : TripStatus.FINISHED;
    }

    /**
     * Returns the current trip status.
     *
     * @return the current status
     */
    public TripStatus status() {
        return status;
    }

    /**
     * Returns a read-only copy of the trip members.
     *
     * @return the members
     */
    public List<Member> members() {
        return List.copyOf(members);
    }

    /**
     * Returns a read-only copy of the trip expenses.
     *
     * @return the expenses
     */
    public List<Expense> expenses() {
        return List.copyOf(expenses);
    }

    /**
     * Returns a read-only copy of the recorded payments.
     *
     * @return the payments
     */
    public List<Transfer> payments() {
        return List.copyOf(payments);
    }

    private Member findMember(String name) {
        Member requested = new Member(name);
        int index = members.indexOf(requested);

        if (index == -1) {
            throw new IllegalArgumentException("Unknown member: " + name);
        }

        return members.get(index);
    }
}
