package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileTripRepositoryTest {

    @TempDir
    Path folder;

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
    void savesAndLoadsTripCorrectly() throws IOException {
        var original = handExample();
        original.finish();
        original.recordPayment("Sara", "Liam", 500);

        Path file = folder.resolve("trip.txt");
        var repository = new FileTripRepository(
                file, new GreedySettlementStrategy());

        repository.save(original);
        TripLedger loaded = repository.load();

        assertEquals(original.members(), loaded.members());
        assertEquals(original.expenses(), loaded.expenses());
        assertEquals(original.payments(), loaded.payments());
        assertEquals(original.status(), loaded.status());
        assertEquals(original.balances(), loaded.balances());
    }

    @Test
    void savesAndLoadsTripWithNoExpenses() throws IOException {
        var original = new TripLedger(new GreedySettlementStrategy());
        original.addMember("Liam");
        original.addMember("Brian");

        Path file = folder.resolve("empty.txt");
        var repository = new FileTripRepository(
                file, new GreedySettlementStrategy());

        repository.save(original);
        TripLedger loaded = repository.load();

        assertEquals(original.members(), loaded.members());
        assertTrue(loaded.expenses().isEmpty());
        assertTrue(loaded.payments().isEmpty());
        assertEquals(TripStatus.ACTIVE, loaded.status());
    }

    @Test
    void preservesNamesAndDescriptionsWithSpecialCharacters()
            throws IOException {
        var original = new TripLedger(new GreedySettlementStrategy());
        original.addMember("Mary Jane");
        original.addMember("Liam");

        original.addExpense(
                "Mary Jane",
                1500,
                "Dinner, drinks & tip",
                List.of("Mary Jane", "Liam"));

        Path file = folder.resolve("tricky.txt");
        var repository = new FileTripRepository(
                file, new GreedySettlementStrategy());

        repository.save(original);
        TripLedger loaded = repository.load();

        assertEquals(original.members(), loaded.members());
        assertEquals(original.expenses(), loaded.expenses());
        assertEquals(original.balances(), loaded.balances());
    }

    @Test
    void failedSavePreservesPreviousFileAndDeletesTemporaryFile()
            throws IOException {
        var original = handExample();
        original.finish();

        Path file = folder.resolve("trip.txt");
        var normalRepository = new FileTripRepository(
                file, new GreedySettlementStrategy());

        normalRepository.save(original);

        var replacement = new TripLedger(new GreedySettlementStrategy());
        replacement.addMember("Alex");
        replacement.addMember("Sam");
        replacement.addExpense(
                "Alex", 2000, "Hotel", List.of("Alex", "Sam"));

        var failingRepository = new FileTripRepository(
                file, new GreedySettlementStrategy()) {

            @Override
            protected void writeLines(Path temp, List<String> lines)
                    throws IOException {
                Files.write(
                        temp,
                        lines.subList(0, Math.max(1, lines.size() / 2)),
                        StandardCharsets.UTF_8);

                throw new IOException("simulated crash");
            }
        };

        assertThrows(IOException.class,
                () -> failingRepository.save(replacement));

        TripLedger loaded = normalRepository.load();

        assertEquals(original.members(), loaded.members());
        assertEquals(original.expenses(), loaded.expenses());
        assertEquals(original.status(), loaded.status());

        try (Stream<Path> files = Files.list(folder)) {
            assertFalse(files.anyMatch(path ->
                    path.getFileName().toString().endsWith(".tmp")));
        }
    }

    @Test
    void loadingMissingFileThrowsIOException() {
        Path file = folder.resolve("missing.txt");
        var repository = new FileTripRepository(
                file, new GreedySettlementStrategy());

        assertThrows(IOException.class, repository::load);
    }

    @Test
    void corruptRecordReportsLineNumber() throws IOException {
        Path file = folder.resolve("corrupt.txt");

        Files.write(file, List.of(
                "TRIP 1",
                "STATUS ACTIVE",
                "BLAH invalid"
        ));

        var repository = new FileTripRepository(
                file, new GreedySettlementStrategy());

        IOException exception = assertThrows(
                IOException.class, repository::load);

        assertTrue(exception.getMessage().contains("Line 3"));
    }

    @Test
    void invalidAmountReportsLineNumber() throws IOException {
        Path file = folder.resolve("amount.txt");

        Files.write(file, List.of(
                "TRIP 1",
                "STATUS ACTIVE",
                "MEMBER Liam",
                "MEMBER Brian",
                "EXPENSE Liam abc Lunch Liam,Brian"
        ));

        var repository = new FileTripRepository(
                file, new GreedySettlementStrategy());

        IOException exception = assertThrows(
                IOException.class, repository::load);

        assertTrue(exception.getMessage().contains("Line 5"));
    }

    @Test
    void badHeaderThrowsIOException() throws IOException {
        Path file = folder.resolve("header.txt");
        Files.writeString(file, "NOT A TRIP");

        var repository = new FileTripRepository(
                file, new GreedySettlementStrategy());

        assertThrows(IOException.class, repository::load);
    }

    @Test
    void inconsistentSettledTripThrowsIOException() throws IOException {
        Path file = folder.resolve("inconsistent.txt");

        Files.write(file, List.of(
                "TRIP 1",
                "STATUS SETTLED",
                "MEMBER Liam",
                "MEMBER Brian",
                "EXPENSE Liam 100 Lunch Liam,Brian"
        ));

        var repository = new FileTripRepository(
                file, new GreedySettlementStrategy());

        IOException exception = assertThrows(
                IOException.class, repository::load);

        assertTrue(exception.getMessage().contains("Invalid trip data"));
    }
}
