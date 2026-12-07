package ca.yorku.cssd2101.splitter;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class MainTest {

    @Test
    void mainPrintsTheApplicationTitle() {
        var originalIn = System.in;
        var originalOut = System.out;

        var input = new ByteArrayInputStream("0\n".getBytes(StandardCharsets.UTF_8));
        var captured = new ByteArrayOutputStream();

        try {
            System.setIn(input);
            System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));

            Main.main(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        assertTrue(captured.toString(StandardCharsets.UTF_8)
                .contains("Trip Expense Splitter"));
    }
}
