package riskradar;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/** Console input helpers that keep asking until the answer is valid. */
final class Input {

    /** Thrown when the input stream ends (Ctrl+D / Ctrl+Z), so the program can exit cleanly. */
    static class EndOfInput extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private static final BufferedReader IN = new BufferedReader(new InputStreamReader(System.in));

    private Input() { }

    static String line(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        try {
            String s = IN.readLine();
            if (s == null) {
                throw new EndOfInput();
            }
            return s.trim();
        } catch (IOException e) {
            throw new EndOfInput();
        }
    }

    /** Keeps asking until the text is not empty. */
    static String required(String prompt) {
        while (true) {
            String s = line(prompt);
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("  This cannot be empty.");
        }
    }

    static int integer(String prompt, int min, int max) {
        while (true) {
            String s = line(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) {
                    return v;
                }
            } catch (NumberFormatException ignored) {
                // fall through to the message
            }
            System.out.println("  Enter a whole number from " + min + " to " + max + ".");
        }
    }

    static double number(String prompt, double min, double max) {
        while (true) {
            String s = line(prompt);
            try {
                double v = Double.parseDouble(s);
                if (v >= min && v <= max) {
                    return v;
                }
            } catch (NumberFormatException ignored) {
                // fall through to the message
            }
            System.out.println("  Enter a number from " + (int) min + " to " + (int) max + ".");
        }
    }
}
