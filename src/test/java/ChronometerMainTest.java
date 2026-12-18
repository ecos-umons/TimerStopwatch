import gui.HeadlessGUI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import states.Context;
import states.stopwatch.AbstractStopwatch;
import states.stopwatch.RunningStopwatch;
import states.timer.AbstractTimer;

import javax.swing.SwingUtilities;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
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
        AbstractTimer.resetInitialValues();
        AbstractStopwatch.resetInitialValues();
    }

    @AfterEach
    void stopTimer() throws Exception {
        if (timer != null) SwingUtilities.invokeAndWait(timer::stop);
    }

    @Test
    void stepUpdatesGuiBeforeTicking() {
        HeadlessGUI g = new HeadlessGUI(c);
        c.currentState = RunningStopwatch.Instance();
        ChronometerMain main = new ChronometerMain(c, g);

        main.step();

        // the GUI shows the value before the tick, as in the original loop
        assertEquals("totalTime = 0", g.myText1.getText());
        // and the state machine has been ticked once
        assertEquals("totalTime = 1", c.getDisplayText());
    }

    @Test
    void startShowsInitialStateImmediately() throws Exception {
        HeadlessGUI g = new HeadlessGUI(c);
        ChronometerMain main = new ChronometerMain(c, g);

        SwingUtilities.invokeAndWait(() -> timer = main.start(60_000));

        assertTrue(timer.isRunning());
        assertEquals("memTimer = 0", g.myText1.getText());
        assertEquals("timer", g.myText2.getText());
        assertEquals("IdleTimer", g.myText3.getText());
    }

    @Test
    void periodicStepsRunOnEventDispatchThread() throws Exception {
        CountDownLatch threeUpdates = new CountDownLatch(3);
        AtomicBoolean allOnEdt = new AtomicBoolean(true);
        HeadlessGUI g = new HeadlessGUI(c) {
            @Override
            public void updateUI(Context ctx) {
                if (!SwingUtilities.isEventDispatchThread()) allOnEdt.set(false);
                super.updateUI(ctx);
                threeUpdates.countDown();
            }
        };
        c.currentState = RunningStopwatch.Instance();
        ChronometerMain main = new ChronometerMain(c, g);

        SwingUtilities.invokeAndWait(() -> timer = main.start(10));

        assertTrue(threeUpdates.await(5, TimeUnit.SECONDS), "GUI should be updated periodically");
        assertTrue(allOnEdt.get(), "all GUI updates should happen on the Event Dispatch Thread");
        assertTrue(AbstractStopwatch.getTotalTime() >= 1, "the state machine should have been ticked");
    }

    @Test
    void consoleArgumentStartsConsoleUI() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("r\nq\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(bytes, true, StandardCharsets.UTF_8));
            ChronometerMain.main(new String[] {"--console"});
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        String output = bytes.toString(StandardCharsets.UTF_8);
        // the console shows the initial state, and the new state after the command r
        assertTrue(output.contains("IdleTimer"), output);
        assertTrue(output.contains("SetTimer"), output);
    }

    @Test
    void consoleModeDisablesStateLogging() {
        // record all messages logged by the states, while running a script in console mode
        Logger stateLogger = Logger.getLogger("states.ClockState");
        List<LogRecord> records = new ArrayList<>();
        Handler handler = new Handler() {
            @Override public void publish(LogRecord logRecord) { records.add(logRecord); }
            @Override public void flush() {}
            @Override public void close() {}
        };
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        stateLogger.addHandler(handler);
        try {
            System.setIn(new ByteArrayInputStream("r\nr\nq\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
            ChronometerMain.main(new String[] {"--console"});
            assertTrue(records.isEmpty(), "no state transitions should be logged in console mode");
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
            stateLogger.removeHandler(handler);
            Logger.getLogger("states").setLevel(null); // restore the default logging for the other tests
        }
    }

    @Test
    void unknownArgumentPrintsUsage() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("r\nq\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
            ChronometerMain.main(new String[] {"--unknown"});
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
        assertTrue(err.toString(StandardCharsets.UTF_8).startsWith("Usage:"), err.toString(StandardCharsets.UTF_8));
        assertEquals("", out.toString(StandardCharsets.UTF_8)); // neither the console nor the GUI is started
    }
}
