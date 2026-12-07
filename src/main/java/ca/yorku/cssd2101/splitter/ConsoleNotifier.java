package ca.yorku.cssd2101.splitter;

import java.io.PrintStream;
import java.util.List;
import java.util.Objects;

/**
 * Prints settlement notifications to a console output stream.
 */
public class ConsoleNotifier implements TripObserver {

    private final PrintStream output;

    /**
     * Creates a console notifier.
     *
     * @param output the stream used to print notifications
     * @throws NullPointerException if output is null
     */
    public ConsoleNotifier(PrintStream output) {
        this.output = Objects.requireNonNull(output, "Output cannot be null");
    }

    /**
     * Prints a message for each transfer in the settlement plan.
     *
     * @param plan the transfers to print
     */
    @Override
    public void tripFinished(List<Transfer> plan) {
        for (Transfer transfer : plan) {
            output.println(transfer.from().name() + ", you owe "
                    + transfer.to().name() + " "
                    + Money.format(transfer.amountCents()));
        }
    }
}
