package ca.yorku.cssd2101.splitter;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Saves and loads trips using a versioned plain-text file.
 */
public class FileTripRepository implements TripRepository {

    private final Path file;
    private final SettlementStrategy strategy;

    /**
     * Creates a repository for the given file.
     *
     * @param file the save-file path
     * @param strategy the strategy used to rebuild loaded trips
     * @throws NullPointerException if either argument is null
     */
    public FileTripRepository(Path file, SettlementStrategy strategy) {
        this.file = Objects.requireNonNull(file, "File cannot be null")
                .toAbsolutePath();
        this.strategy = Objects.requireNonNull(strategy, "Strategy cannot be null");
    }

    /**
     * Saves a trip using a temporary file and an atomic replacement.
     *
     * @param trip the trip to save
     * @throws NullPointerException if trip is null
     * @throws IOException if saving fails
     */
    @Override
    public void save(TripLedger trip) throws IOException {
        Objects.requireNonNull(trip, "Trip cannot be null");

        List<String> lines = new ArrayList<>();
        lines.add("TRIP 1");
        lines.add("STATUS " + trip.status());

        for (Member member : trip.members()) {
            lines.add("MEMBER " + encode(member.name()));
        }

        for (Expense expense : trip.expenses()) {
            String split = expense.splitAmong().stream()
                    .map(Member::name)
                    .map(FileTripRepository::encode)
                    .reduce((first, second) -> first + "," + second)
                    .orElse("");

            lines.add("EXPENSE "
                    + encode(expense.payer().name()) + " "
                    + expense.amountCents() + " "
                    + encode(expense.description()) + " "
                    + split);
        }

        for (Transfer payment : trip.payments()) {
            lines.add("PAYMENT "
                    + encode(payment.from().name()) + " "
                    + encode(payment.to().name()) + " "
                    + payment.amountCents());
        }

        Path parent = file.getParent();
        Files.createDirectories(parent);

        Path temp = Files.createTempFile(parent, "trip", ".tmp");

        try {
            writeLines(temp, lines);
            Files.move(temp, file,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException exception) {
            Files.deleteIfExists(temp);
            throw exception;
        }
    }

    /**
     * Writes the save-file lines to the temporary file.
     * This method can be overridden to test failed writes.
     *
     * @param temp the temporary file
     * @param lines the lines to write
     * @throws IOException if writing fails
     */
    protected void writeLines(Path temp, List<String> lines) throws IOException {
        Files.write(temp, lines, StandardCharsets.UTF_8);
    }

    /**
     * Loads a trip from the save file.
     *
     * @return the loaded trip
     * @throws IOException if the file is missing, corrupt, or invalid
     */
    @Override
    public TripLedger load() throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        if (lines.isEmpty() || !lines.get(0).equals("TRIP 1")) {
            throw new IOException("Line 1: invalid or missing TRIP 1 header");
        }

        TripStatus status = null;
        List<Member> members = new ArrayList<>();
        List<Expense> expenses = new ArrayList<>();
        List<Transfer> payments = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String[] parts = lines.get(i).split(" ", -1);

            try {
                switch (parts[0]) {
                    case "STATUS" -> {
                        if (parts.length != 2 || status != null) {
                            throw new IllegalArgumentException("Invalid STATUS record");
                        }
                        status = TripStatus.valueOf(parts[1]);
                    }
                    case "MEMBER" -> {
                        if (parts.length != 2) {
                            throw new IllegalArgumentException("Invalid MEMBER record");
                        }
                        members.add(new Member(decode(parts[1])));
                    }
                    case "EXPENSE" -> {
                        if (parts.length != 5) {
                            throw new IllegalArgumentException("Invalid EXPENSE record");
                        }

                        Member payer = new Member(decode(parts[1]));
                        long cents = Long.parseLong(parts[2]);
                        String description = decode(parts[3]);

                        List<Member> split = new ArrayList<>();
                        for (String name : parts[4].split(",", -1)) {
                            split.add(new Member(decode(name)));
                        }

                        expenses.add(new Expense(payer, cents, description, split));
                    }
                    case "PAYMENT" -> {
                        if (parts.length != 4) {
                            throw new IllegalArgumentException("Invalid PAYMENT record");
                        }

                        payments.add(new Transfer(
                                new Member(decode(parts[1])),
                                new Member(decode(parts[2])),
                                Long.parseLong(parts[3])));
                    }
                    default -> throw new IllegalArgumentException(
                            "Unknown record type " + parts[0]);
                }
            } catch (IllegalArgumentException | NullPointerException exception) {
                throw new IOException(
                        "Line " + lineNumber + ": " + exception.getMessage(),
                        exception);
            }
        }


        if (status == null) {
            throw new IOException("Line 2: missing STATUS record");
        }

        try {
            return TripLedger.restore(strategy, members, expenses, payments, status);
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new IOException(
                    "Invalid trip data: " + exception.getMessage(),
                    exception);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
