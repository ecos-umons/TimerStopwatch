package gui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.StringJoiner;

import states.ClockState;
import states.Context;

/**
 * A purely text-based, line-based user interface that runs in any terminal.
 * <p>
 * Each line entered by the user is a command: one of the three buttons
 * (l = left, u = up, r = right), or t [n] to let the clock advance by n ticks.
 * After each command, a single status line shows the mode, the current state,
 * the display text and the current meaning of the three buttons.
 * <p>
 * This is the manual mode: the clock only advances when the user enters a tick command.
 * As a result, the entire behaviour can be executed deterministically,
 * e.g. by redirecting a script of commands to the standard input.
 */
public class ConsoleUI {

    static final String HELP =
        "Commands: l = left, u = up, r = right, t [n] = advance the clock by n ticks (default 1),"
        + " s or empty line = status, h = help, q = quit";

    private static final char BELL = '\u0007';

    private final Context c;
    private final PrintStream out;

    public ConsoleUI(Context c, PrintStream out) {
        this.c = c;
        this.out = out;
    }

    // the mode, the state, the display text and the meaning of the buttons that can be used
    public String statusLine() {
        StringJoiner buttons = new StringJoiner("  ");
        addButton(buttons, "l", c.getLeftText());
        addButton(buttons, "u", c.getUpText());
        addButton(buttons, "r", c.getRightText());
        String line = "[" + c.getModeText() + "] " + c.getStateText() + " | " + c.getDisplayText() + " | " + buttons;
        // while the timer is ringing, beep once on every update (as in HeadlessGUI):
        return c.isRinging() ? line + BELL : line;
    }

    public void printStatus() {
        out.println(statusLine());
    }

    // add the command and meaning of a button, unless the button is unused
    private static void addButton(StringJoiner buttons, String command, String text) {
        if (!ClockState.UNUSED.equals(text)) {
            buttons.add(command + ": " + text);
        }
    }

    // handle a single command; returns false if the user wants to quit
    public boolean handle(String line) {
        String[] words = line.trim().toLowerCase(Locale.ROOT).split("\\s+");
        switch (words[0]) {
            case "l", "left"   -> { c.left(); printStatus(); }
            case "u", "up"     -> { c.up(); printStatus(); }
            case "r", "right"  -> { c.right(); printStatus(); }
            case "t", "tick"   -> tick(words);
            case "", "s", "status" -> printStatus();
            case "h", "help"   -> out.println(HELP);
            case "q", "quit"   -> { return false; }
            default -> out.println("Unknown command: " + line.trim() + " (type h for help)");
        }
        return true;
    }

    private void tick(String[] words) {
        int ticks = 1;
        if (words.length > 1) {
            try {
                ticks = Integer.parseInt(words[1]);
            } catch (NumberFormatException e) {
                ticks = 0; // reported as invalid below
            }
        }
        if (ticks < 1) {
            out.println("Invalid number of ticks: " + words[1] + " (should be a positive number)");
            return;
        }
        for (int i = 0; i < ticks; i++) {
            c.tick();
        }
        printStatus();
    }

    // handle all commands read from the input, until the user quits or the input ends
    public void run(BufferedReader in) {
        out.println("Type h for help, q to quit");
        printStatus();
        try {
            String line = in.readLine();
            // handle each line, until the user quits or the input ends
            while (line != null && handle(line)) {
                line = in.readLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
