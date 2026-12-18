package states;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static states.TestHelpers.*;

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
	}

	@Test
	void testInitiallyNotRinging() {
		assertSame(IdleTimer.Instance(), c.currentState);
		assertFalse(c.isRinging());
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
		assertFalse(c.isRinging());
	}

	@Test
	void testRingSetOnEntry() {
		goToRingingTimer(c);
		assertTrue(c.isRinging());
	}

	@Test
	void testContextIsRinging() {
		assertFalse(c.isRinging());
		goToRingingTimer(c);
		assertTrue(c.isRinging());
		c.right(); // RingingTimer --right--> IdleTimer
		assertFalse(c.isRinging());
	}

	@Test
	void testRemainsRingingOnTick() {
		goToRingingTimer(c);
		c.tick();
		c.tick();
		assertSame(RingingTimer.Instance(), c.currentState);
		assertTrue(c.isRinging());
	}

	@Test
	void testRingResetOnExitThroughReset() {
		goToRingingTimer(c);
		c.right(); // RingingTimer --right--> IdleTimer
		assertSame(IdleTimer.Instance(), c.currentState);
		assertFalse(c.isRinging());
	}

	@Test
	void testRingResetOnExitToStopwatch() {
		goToRingingTimer(c);
		c.left(); // RingingTimer --left--> stopwatch mode
		assertSame(ResetStopwatch.Instance(), c.currentState);
		assertFalse(c.isRinging());
	}

	@Test
	void testRingSetAgainWhenReturningThroughHistory() {
		goToRingingTimer(c);
		c.left(); // RingingTimer --left--> stopwatch mode
		c.left(); // back to timer mode, through the history state
		assertSame(RingingTimer.Instance(), c.currentState);
		assertTrue(c.isRinging());
	}

	@Test
	void testNewContextIsNotRinging() {
		goToRingingTimer(c);
		// the ring variable belongs to a context, so a new context is not ringing
		assertFalse(new Context().isRinging());
		assertTrue(c.isRinging());
	}

}
