package ca.yorku.cssd2101.splitter;

import java.nio.file.Path;
import java.util.Scanner;

/**
 * Starts the trip expense splitter.
 */
public final class Main {

    private Main() {
    }

    /**
     * Program entry point.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        GreedySettlementStrategy strategy = new GreedySettlementStrategy();

        TripLedger ledger = new TripLedger(strategy);
        Scanner scanner = new Scanner(System.in);

        FileTripRepository repository =
                new FileTripRepository(Path.of("trip.txt"), strategy);

        CsvBankImporter importer = new CsvBankImporter();

        ConsoleApp app = new ConsoleApp(
                ledger,
                scanner,
                System.out,
                repository,
                importer);

        System.out.println("Trip Expense Splitter");
        app.run();
    }
}
