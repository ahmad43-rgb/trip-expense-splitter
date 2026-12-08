package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConsoleAppTest {

    @TempDir
    Path tempDir;

    @Test
    void quitsWhenZeroIsEntered() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        ConsoleApp app = createApp("0\n", output, ledger);
        app.run();

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Goodbye!"));
    }

    @Test
    void addsMembersAndExpense() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        String input = """
                1
                Liam
                1
                Brian
                2
                Liam
                20
                Dinner
                0
                0
                """;

        ConsoleApp app = createApp(input, output, ledger);
        app.run();

        assertEquals(2, ledger.members().size());
        assertEquals(1, ledger.expenses().size());
        assertEquals(2000, ledger.expenses().get(0).amountCents());
    }

    @Test
    void invalidAmountDoesNotAddExpense() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        String input = """
                1
                Liam
                2
                Liam
                abc
                4
                0
                """;

        ConsoleApp app = createApp(input, output, ledger);
        app.run();

        assertTrue(ledger.expenses().isEmpty());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Error:"));
    }

    @Test
    void cancelsCsvImportWhenInvalidRowsAreRejected() throws IOException {
        Path csv = tempDir.resolve("transactions.csv");

        Files.writeString(csv, """
                date,description,amount
                2026-12-01,Groceries,40.00
                invalid-date,Invalid transaction,20.00
                """);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        String input = """
                1
                Liam
                3
                """ + csv + """

                Liam
                n
                0
                """;

        ConsoleApp app = createApp(input, output, ledger);
        app.run();

        assertTrue(ledger.expenses().isEmpty());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Import cancelled."));
    }

    @Test
    void importsValidCsvRowsWhenConfirmed() throws IOException {
        Path csv = tempDir.resolve("transactions.csv");

        Files.writeString(csv, """
                date,description,amount
                2026-12-01,Groceries,40.00
                invalid-date,Invalid transaction,20.00
                """);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        String input = """
                1
                Liam
                3
                """ + csv + """

                Liam
                y
                0
                0
                """;

        ConsoleApp app = createApp(input, output, ledger);
        app.run();

        assertEquals(1, ledger.expenses().size());
        assertEquals(4000, ledger.expenses().get(0).amountCents());
        assertTrue(output.toString(StandardCharsets.UTF_8)
                .contains("1 transaction(s) imported."));
    }

    @Test
    void finishingTripPrintsNotifications() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        String input = """
                1
                Liam
                1
                Brian
                2
                Liam
                10
                Dinner
                0
                6
                0
                """;

        ConsoleApp app = createApp(input, output, ledger);
        app.run();

        String result = output.toString(StandardCharsets.UTF_8);

        assertEquals(TripStatus.FINISHED, ledger.status());
        assertTrue(result.contains("Brian, you owe Liam $5.00"));
        assertTrue(result.contains("Trip finished."));
    }

    @Test
    void handExampleDisplaysCorrectSettlementPlan() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        String input = """
                1
                Liam
                1
                Brian
                1
                Sara
                2
                Liam
                20
                Gas
                2,3
                2
                Brian
                9
                Snacks
                2,3
                5
                0
                """;

        ConsoleApp app = createApp(input, output, ledger);
        app.run();

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("Sara pays Liam $14.50"));
        assertTrue(result.contains("Brian pays Liam $5.50"));
    }

    @Test
    void saveLoadAndFinishKeepsNotificationsWorking() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        GreedySettlementStrategy strategy = new GreedySettlementStrategy();
        TripLedger ledger = new TripLedger(strategy);

        TripRepository repository = new FileTripRepository(
                tempDir.resolve("trip.txt"),
                strategy);

        String input = """
                1
                Liam
                1
                Brian
                1
                Sara
                2
                Liam
                20
                Gas
                2,3
                2
                Brian
                9
                Snacks
                2,3
                8
                9
                6
                0
                """;

        ConsoleApp app = new ConsoleApp(
                ledger,
                new Scanner(input),
                new PrintStream(output, true, StandardCharsets.UTF_8),
                repository,
                new CsvBankImporter());

        app.run();

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("Trip saved."));
        assertTrue(result.contains("Trip loaded."));
        assertTrue(result.contains("Sara, you owe Liam $14.50"));
        assertTrue(result.contains("Trip finished."));
    }

    @Test
    void invalidCsvSplitSelectionIsAskedAgain() throws IOException {
        Path csv = tempDir.resolve("transactions.csv");

        Files.writeString(csv, """
                date,description,amount
                2026-12-01,Groceries,40.00
                2026-12-02,Gas,30.00
                """);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        String input = """
                1
                Liam
                1
                Brian
                3
                """ + csv + """

                Liam
                0
                9
                0
                0
                """;

        ConsoleApp app = createApp(input, output, ledger);
        app.run();

        String result = output.toString(StandardCharsets.UTF_8);

        assertEquals(2, ledger.expenses().size());
        assertTrue(result.contains("Invalid selection:"));
        assertTrue(result.contains("2 transaction(s) imported."));
    }

    @Test
    void duplicateCsvSplitSelectionIsAskedAgain() throws IOException {
        Path csv = tempDir.resolve("transactions.csv");

        Files.writeString(csv, """
                date,description,amount
                2026-12-01,Groceries,40.00
                2026-12-02,Gas,30.00
                """);

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        String input = """
                1
                Liam
                1
                Brian
                3
                """ + csv + """

                Liam
                0
                2,2
                0
                0
                """;

        ConsoleApp app = createApp(input, output, ledger);
        app.run();

        String result = output.toString(StandardCharsets.UTF_8);

        assertEquals(2, ledger.expenses().size());
        assertTrue(result.contains("Invalid selection:"));
        assertTrue(result.contains("2 transaction(s) imported."));
    }

    @Test
    void recordsPaymentsAndDisplaysZeroBalancesThroughMenu() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());

        String input = """
            1
            Liam
            1
            Brian
            1
            Sara
            2
            Liam
            20
            Gas
            2,3
            2
            Brian
            9
            Snacks
            2,3
            6
            7
            Sara
            Liam
            14.50
            7
            Brian
            Liam
            5.50
            4
            0
            """;

        ConsoleApp app = createApp(input, output, ledger);
        app.run();

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("Payment recorded."));
        assertTrue(result.contains("Liam: +$0.00"));
        assertEquals(TripStatus.SETTLED, ledger.status());
    }

    private ConsoleApp createApp(
            String input,
            ByteArrayOutputStream output,
            TripLedger ledger) {

        TripRepository repository = new TripRepository() {
            private TripLedger savedTrip;

            @Override
            public void save(TripLedger trip) {
                savedTrip = trip;
            }

            @Override
            public TripLedger load() {
                if (savedTrip == null) {
                    throw new IllegalStateException("No saved trip");
                }

                return savedTrip;
            }
        };

        return new ConsoleApp(
                ledger,
                new Scanner(input),
                new PrintStream(output, true, StandardCharsets.UTF_8),
                repository,
                new CsvBankImporter());
    }

    @Test
    void menuIsShownBeforeAnyInput() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        TripLedger ledger = new TripLedger(new GreedySettlementStrategy());
        ConsoleApp app = createApp("", output, ledger);

        app.run();

        assertTrue(output.toString().contains("1) Add member"));
    }
}
