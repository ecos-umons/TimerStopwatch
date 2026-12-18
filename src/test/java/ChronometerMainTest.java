import gui.HeadlessGUI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import states.Context;
import states.stopwatch.AbstractStopwatch;
import states.stopwatch.RunningStopwatch;
import states.timer.AbstractTimer;

import javax.swing.SwingUtilities;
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
}
