package states;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.stopwatch.*;
import states.timer.*;

/* Tests for the boolean variable ring of the statechart specification:
 * it is set to true upon entry in the Ringing state,
 * and set to false upon exit from the Ringing state.
 */
class RingingTimerTest {

	private Context c;

	@BeforeEach
	void setup() {
		c = new Context();
		//before each test, reset the timer values to avoid interference between tests:
		AbstractTimer.resetInitialValues();
		AbstractStopwatch.resetInitialValues();
	}

	// bring the timer from IdleTimer into the RingingTimer state
	private void goToRingingTimer() {
		c.right(); // IdleTimer --right--> SetTimer
		c.tick();  // memTimer = 1
		c.right(); // SetTimer --right--> IdleTimer
		c.up();    // IdleTimer --up--> RunningTimer, with timer = 1
		c.tick();  // timer = 0, so RunningTimer --> RingingTimer
		assertSame(RingingTimer.Instance(), c.currentState);
	}

	@Test
	void testInitiallyNotRinging() {
		assertSame(IdleTimer.Instance(), c.currentState);
		assertFalse(AbstractTimer.getRing());
	}

	@Test
	void testNotRingingWhileRunning() {
		c.right(); // IdleTimer --right--> SetTimer
		c.tick();
		c.tick();  // memTimer = 2
		c.right(); // SetTimer --right--> IdleTimer
		c.up();    // IdleTimer --up--> RunningTimer, with timer = 2
		c.tick();  // timer = 1
		assertSame(RunningTimer.Instance(), c.currentState);
		assertFalse(AbstractTimer.getRing());
	}

	@Test
	void testRingSetOnEntry() {
		goToRingingTimer();
		assertTrue(AbstractTimer.getRing());
	}

	@Test
	void testContextIsRinging() {
		assertFalse(c.isRinging());
		goToRingingTimer();
		assertTrue(c.isRinging());
		c.right(); // RingingTimer --right--> IdleTimer
		assertFalse(c.isRinging());
	}

	@Test
	void testRemainsRingingOnTick() {
		goToRingingTimer();
		c.tick();
		c.tick();
		assertSame(RingingTimer.Instance(), c.currentState);
		assertTrue(AbstractTimer.getRing());
	}

	@Test
	void testRingResetOnExitThroughReset() {
		goToRingingTimer();
		c.right(); // RingingTimer --right--> IdleTimer
		assertSame(IdleTimer.Instance(), c.currentState);
		assertFalse(AbstractTimer.getRing());
	}

	@Test
	void testRingResetOnExitToStopwatch() {
		goToRingingTimer();
		c.left(); // RingingTimer --left--> stopwatch mode
		assertSame(ResetStopwatch.Instance(), c.currentState);
		assertFalse(AbstractTimer.getRing());
	}

	@Test
	void testRingSetAgainWhenReturningThroughHistory() {
		goToRingingTimer();
		c.left(); // RingingTimer --left--> stopwatch mode
		c.left(); // back to timer mode, through the history state
		assertSame(RingingTimer.Instance(), c.currentState);
		assertTrue(AbstractTimer.getRing());
	}

	@Test
	void testResetInitialValuesResetsRing() {
		goToRingingTimer();
		AbstractTimer.resetInitialValues();
		assertFalse(AbstractTimer.getRing());
	}

}
