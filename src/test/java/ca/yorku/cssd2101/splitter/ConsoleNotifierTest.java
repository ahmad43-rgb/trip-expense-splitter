package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

class ConsoleNotifierTest {

    @Test
    void printsSettlementNotifications() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(output, true, StandardCharsets.UTF_8);

        ConsoleNotifier notifier = new ConsoleNotifier(printStream);

        List<Transfer> plan = List.of(
                new Transfer(new Member("Sara"), new Member("Liam"), 1450));

        notifier.tripFinished(plan);

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("Sara, you owe Liam $14.50"));
    }

    @Test
    void emptyPlanPrintsNothing() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(output, true, StandardCharsets.UTF_8);

        ConsoleNotifier notifier = new ConsoleNotifier(printStream);

        notifier.tripFinished(List.of());

        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void rejectsNullPrintStream() {
        assertThrows(NullPointerException.class,
                () -> new ConsoleNotifier(null));
    }
}
