package main;

import gui.HeadlessGUI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import states.ClockState;
import states.Context;
import states.RecordingHandler;

import javax.swing.SwingUtilities;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;
import javax.swing.Timer;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the main loop of the application: every period, the GUI is updated
 * and the state machine is ticked, all on the Swing Event Dispatch Thread (EDT).
 * These tests use the HeadlessGUI, so they also run on CI servers without a screen.
 */
class ChronometerMainTest {

    private Context c;
    private Timer timer;

    @BeforeEach
    void setup() {
        c = new Context();
    }

    @AfterEach
    void stopTimer() throws Exception {
        if (timer != null) {
            SwingUtilities.invokeAndWait(timer::stop);
        }
    }

    @Test
    void stepUpdatesGuiBeforeTicking() {
        HeadlessGUI g = new HeadlessGUI(c);
        c.left(); // go to stopwatch mode
        c.up(); // RunningStopwatch
        ChronometerMain main = new ChronometerMain(c, g);

        main.step();

        // the GUI shows the value before the tick, as in the original loop
        assertEquals("totalTime = 0", g.getDisplayLabel().getText());
        // and the state machine has been ticked once
        assertEquals("totalTime = 1", c.getDisplayText());
    }

    @Test
    void startShowsInitialStateImmediately() throws Exception {
        HeadlessGUI g = new HeadlessGUI(c);
        ChronometerMain main = new ChronometerMain(c, g);

        SwingUtilities.invokeAndWait(() -> { timer = main.start(60_000); });

        assertTrue(timer.isRunning());
        assertEquals("memTimer = 0", g.getDisplayLabel().getText());
        assertEquals("timer", g.getModeLabel().getText());
        assertEquals("IdleTimer", g.getStateLabel().getText());
    }

    @Test
    void periodicStepsRunOnEventDispatchThread() throws Exception {
        CountDownLatch threeUpdates = new CountDownLatch(3);
        AtomicBoolean allOnEdt = new AtomicBoolean(true);
        HeadlessGUI g = new HeadlessGUI(c) {
            @Override
            public void updateUI(Context ctx) {
                if (!SwingUtilities.isEventDispatchThread()) {
                    allOnEdt.set(false);
                }
                super.updateUI(ctx);
                threeUpdates.countDown();
            }
        };
        c.left(); // go to stopwatch mode
        c.up(); // RunningStopwatch
        ChronometerMain main = new ChronometerMain(c, g);

        SwingUtilities.invokeAndWait(() -> { timer = main.start(10); });

        assertTrue(threeUpdates.await(5, TimeUnit.SECONDS), "GUI should be updated periodically");
        assertTrue(allOnEdt.get(), "all GUI updates should happen on the Event Dispatch Thread");
        assertTrue(c.getTotalTime() >= 1, "the state machine should have been ticked");
    }

    // the text printed on System.out and System.err while running ChronometerMain.main
    private record Output(String out, String err) {}

    // run ChronometerMain.main with the given arguments, reading the given input from System.in.
    // PMD's CloseResource rule is suppressed here: the original System.in, System.out and System.err
    // are only kept to be restored afterwards, and must not be closed.
    @SuppressWarnings("PMD.CloseResource")
    private static Output runMain(String input, String... args) {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
            ChronometerMain.main(args);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
        return new Output(out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
    }

    @Test
    void consoleArgumentStartsConsoleUI() {
        String out = runMain("r\nq\n", "--console").out();
        // the console shows the initial state, and the new state after the command r
        assertTrue(out.contains("IdleTimer"), out);
        assertTrue(out.contains("SetTimer"), out);
    }

    @Test
    void consoleModeDisablesStateLogging() {
        // record all messages logged by the states, while running a script in console mode
        Logger stateLogger = Logger.getLogger(ClockState.class.getName());
        RecordingHandler handler = new RecordingHandler();
        stateLogger.addHandler(handler);
        try {
            runMain("r\nr\nq\n", "--console");
            assertTrue(handler.records.isEmpty(), "no state transitions should be logged in console mode");
        } finally {
            stateLogger.removeHandler(handler);
            Logger.getLogger("states").setLevel(null); // restore the default logging for the other tests
        }
    }

    @Test
    void unknownArgumentPrintsUsage() {
        Output output = runMain("r\nq\n", "--unknown");
        assertTrue(output.err().startsWith("Usage:"), output.err());
        assertEquals("", output.out()); // neither the console nor the GUI is started
    }
}
