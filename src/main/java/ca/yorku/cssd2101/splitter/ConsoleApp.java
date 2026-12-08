package ca.yorku.cssd2101.splitter;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

/**
 * Runs the interactive console menu for the trip expense splitter.
 */
public class ConsoleApp {

    private TripLedger ledger;
    private final Scanner scanner;
    private final PrintStream output;
    private final TripRepository repository;
    private final CsvBankImporter importer;

    /**
     * Creates the console application.
     *
     * @param ledger the trip ledger
     * @param scanner the input scanner
     * @param output the output stream
     * @param repository the trip repository
     * @param importer the bank CSV importer
     * @throws NullPointerException if any dependency is null
     */
    public ConsoleApp(
            TripLedger ledger,
            Scanner scanner,
            PrintStream output,
            TripRepository repository,
            CsvBankImporter importer) {

        this.ledger = Objects.requireNonNull(ledger, "Ledger cannot be null");
        this.scanner = Objects.requireNonNull(scanner, "Scanner cannot be null");
        this.output = Objects.requireNonNull(output, "Output cannot be null");
        this.repository = Objects.requireNonNull(repository, "Repository cannot be null");
        this.importer = Objects.requireNonNull(importer, "Importer cannot be null");

        this.ledger.addObserver(new ConsoleNotifier(output));
    }

    /**
     * Runs the menu until the user quits or input ends.
     */
    public void run() {
        boolean running = true;

        while (running) {
            showMenu();

            if (!scanner.hasNextLine()) {
                break;
            }

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> addMember();
                    case "2" -> addExpense();
                    case "3" -> importCsv();
                    case "4" -> showBalances();
                    case "5" -> showSettlementPlan();
                    case "6" -> finishTrip();
                    case "7" -> recordPayment();
                    case "8" -> saveTrip();
                    case "9" -> loadTrip();
                    case "0" -> {
                        output.println("Goodbye!");
                        running = false;
                    }
                    default -> output.println("Invalid menu option.");
                }
            } catch (IllegalArgumentException | IllegalStateException | IOException exception) {
                output.println("Error: " + exception.getMessage());
            }
        }
    }

    private void showMenu() {
        output.println();
        output.println("1) Add member");
        output.println("2) Add expense");
        output.println("3) Import bank CSV");
        output.println("4) Show balances");
        output.println("5) Who owes whom");
        output.println("6) Finish trip");
        output.println("7) Record payment");
        output.println("8) Save");
        output.println("9) Load");
        output.println("0) Quit");
        output.print("Choose an option: ");
    }

    private void addMember() {
        String name = readLine("Member name: ");

        if (name == null) {
            return;
        }

        ledger.addMember(name);
        output.println("Member added.");
    }

    private void addExpense() {
        String payer = readLine("Who paid? ");

        if (payer == null) {
            return;
        }

        String amountText = readLine("Amount: ");

        if (amountText == null) {
            return;
        }

        long amount = Money.parseCents(amountText);

        String description = readLine("Description: ");

        if (description == null) {
            return;
        }

        List<String> splitAmong = readSplitAmong();

        if (splitAmong == null) {
            return;
        }

        ledger.addExpense(payer, amount, description, splitAmong);
        output.println("Expense added.");
    }

    private void importCsv() throws IOException {
        String pathText = readLine("CSV file path: ");

        if (pathText == null) {
            return;
        }

        String payer = readLine("Who paid for these transactions? ");

        if (payer == null) {
            return;
        }

        if (!ledger.members().contains(new Member(payer))) {
            throw new IllegalArgumentException("Payer is not a trip member: " + payer);
        }

        ImportResult result = importer.read(Path.of(pathText));

        for (BadRow badRow : result.badRows()) {
            output.println("Line " + badRow.lineNumber() + ": " + badRow.reason());
        }

        if (!result.badRows().isEmpty()) {
            String answer = readLine("Import valid rows only? (y/n): ");

            if (answer == null || !answer.equalsIgnoreCase("y")) {
                output.println("Import cancelled.");
                return;
            }
        }

        if (result.goodRows().isEmpty()) {
            output.println("No valid rows to import.");
            return;
        }

        List<List<String>> allSplits = new ArrayList<>();

        for (BankRow row : result.goodRows()) {
            output.println();
            output.println("Transaction: " + row.date()
                    + " - " + row.description()
                    + " - " + Money.format(row.amountCents()));

            List<String> splitAmong;

            while (true) {
                try {
                    splitAmong = readSplitAmong();
                    break;
                } catch (IllegalArgumentException exception) {
                    output.println("Invalid selection: " + exception.getMessage());
                }
            }

            if (splitAmong == null) {
                output.println("Import cancelled.");
                return;
            }

            allSplits.add(splitAmong);
        }

        for (int i = 0; i < result.goodRows().size(); i++) {
            BankRow row = result.goodRows().get(i);

            ledger.addExpense(
                    payer,
                    row.amountCents(),
                    row.description(),
                    allSplits.get(i));
        }

        output.println(result.goodRows().size() + " transaction(s) imported.");
    }

    private void showBalances() {
        Map<Member, Long> balances = ledger.balances();

        output.println("Balances:");

        for (Map.Entry<Member, Long> entry : balances.entrySet()) {
            long cents = entry.getValue();
            String amount;

            if (cents < 0) {
                amount = "-" + Money.format(Math.negateExact(cents));
            } else {
                amount = "+" + Money.format(cents);
            }

            output.println(entry.getKey().name() + ": " + amount);
        }
    }

    private void showSettlementPlan() {
        List<Transfer> plan = ledger.settlementPlan();

        if (plan.isEmpty()) {
            output.println("Everyone is settled.");
            return;
        }

        output.println("Settlement plan:");

        for (Transfer transfer : plan) {
            output.println(
                    transfer.from().name()
                            + " pays "
                            + transfer.to().name()
                            + " "
                            + Money.format(transfer.amountCents()));
        }
    }

    private void finishTrip() {
        ledger.finish();
        output.println("Trip finished.");
    }

    private void recordPayment() {
        String from = readLine("Who is paying? ");

        if (from == null) {
            return;
        }

        String to = readLine("Who is receiving the payment? ");

        if (to == null) {
            return;
        }

        String amountText = readLine("Payment amount: ");

        if (amountText == null) {
            return;
        }

        long amount = Money.parseCents(amountText);

        ledger.recordPayment(from, to, amount);
        output.println("Payment recorded.");
    }

    private void saveTrip() throws IOException {
        repository.save(ledger);
        output.println("Trip saved.");
    }

    private void loadTrip() throws IOException {
        ledger = repository.load();
        ledger.addObserver(new ConsoleNotifier(output));
        output.println("Trip loaded.");
    }

    private List<String> readSplitAmong() {
        List<Member> members = ledger.members();

        if (members.isEmpty()) {
            throw new IllegalStateException("Add members before adding expenses.");
        }

        output.println("Who shares this expense?");
        output.println("0) Everyone");

        for (int i = 0; i < members.size(); i++) {
            output.println((i + 1) + ") " + members.get(i).name());
        }

        String answer = readLine("Enter numbers separated by commas: ");

        if (answer == null) {
            return null;
        }

        if (answer.trim().equals("0")) {
            return members.stream().map(Member::name).toList();
        }

        List<String> selected = new ArrayList<>();

        for (String numberText : answer.split(",")) {
            int number = Integer.parseInt(numberText.trim());

            if (number < 1 || number > members.size()) {
                throw new IllegalArgumentException("Invalid member selection.");
            }

            String name = members.get(number - 1).name();

            if (selected.contains(name)) {
                throw new IllegalArgumentException("Member selected twice.");
            }

            selected.add(name);
        }

        return selected;
    }

    private String readLine(String prompt) {
        output.print(prompt);

        if (!scanner.hasNextLine()) {
            return null;
        }

        return scanner.nextLine().trim();
    }
}
