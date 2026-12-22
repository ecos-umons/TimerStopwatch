package states;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static states.ContextHelpers.*;

import states.stopwatch.*;
import states.timer.*;

/* Tests for the boolean variable ring of the statechart specification:
 * it is set to true upon entry in the Ringing state,
 * and set to false upon exit from the Ringing state.
 * (The initial value of ring, and its independence between contexts, are tested in ContextTest.)
 */
class RingingTimerTest {

	private Context c;

	@BeforeEach
	void setup() {
		c = new Context();
	}

	@Test
	void testNotRingingWhileRunning() {
		setMemTimer(c, 2);
		c.up();    // IdleTimer --up--> RunningTimer, with timer = 2
		c.tick();  // timer = 1
		assertSame(RunningTimer.getInstance(), c.getCurrentState());
		assertFalse(c.isRinging());
	}

	@Test
	void testRingSetOnEntry() {
		goToRingingTimer(c);
		assertTrue(c.isRinging());
	}

	@Test
	void testRemainsRingingOnTick() {
		goToRingingTimer(c);
		c.tick();
		c.tick();
		assertSame(RingingTimer.getInstance(), c.getCurrentState());
		assertTrue(c.isRinging());
	}

	@Test
	void testRingResetOnExitThroughReset() {
		goToRingingTimer(c);
		c.right(); // RingingTimer --right--> IdleTimer
		assertSame(IdleTimer.getInstance(), c.getCurrentState());
		assertFalse(c.isRinging());
	}

	@Test
	void testRingResetOnExitToStopwatch() {
		goToRingingTimer(c);
		c.left(); // RingingTimer --left--> stopwatch mode
		assertSame(ResetStopwatch.getInstance(), c.getCurrentState());
		assertFalse(c.isRinging());
	}

	@Test
	void testRingSetAgainWhenReturningThroughHistory() {
		goToRingingTimer(c);
		c.left(); // RingingTimer --left--> stopwatch mode
		c.left(); // back to timer mode, through the history state
		assertSame(RingingTimer.getInstance(), c.getCurrentState());
		assertTrue(c.isRinging());
	}
}
