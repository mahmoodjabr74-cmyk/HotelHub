package ps.najah.hotelhub.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/** Reads and validates console input; re-asks until the input is valid. */
public final class ConsoleIO {
    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleIO(InputStream in, PrintStream out) {
        this.in = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.out = out;
    }

    public void println(String text) {
        out.println(text);
    }

    public void success(String text) {
        out.println("  OK: " + text);
    }

    public void error(String text) {
        out.println("  ERROR: " + text);
    }

    public String line(String prompt) {
        out.print(prompt);
        out.flush();
        try {
            String value = in.readLine();
            if (value == null) {
                throw new EndOfInputException();
            }
            return value.trim();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public int integer(String prompt) {
        while (true) {
            String value = line(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                error("Please enter a whole number.");
            }
        }
    }

    public LocalDate date(String prompt) {
        while (true) {
            String value = line(prompt + " (yyyy-mm-dd): ");
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                error("Please enter a date like 2027-03-10.");
            }
        }
    }

    public YearMonth month(String prompt) {
        while (true) {
            String value = line(prompt + " (yyyy-mm): ");
            try {
                return YearMonth.parse(value);
            } catch (DateTimeParseException e) {
                error("Please enter a month like 2027-03.");
            }
        }
    }
}
