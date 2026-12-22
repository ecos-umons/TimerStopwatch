package states;

// DELIBERATE PMD VIOLATION to test the code scanning dashboard -- do not merge
import java.util.Map;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static states.ContextHelpers.*;

import states.stopwatch.*;
import states.timer.*;

/* The variables of the statechart (memTimer, timer, ring, totalTime, lapTime)
 * and its history states belong to the Context, as in the interface C of the statechart model.
 * The state objects themselves do not store any data, so that they can be shared by all contexts.
 */
class ContextTest {

	// check that the given context is in its initial configuration
	private static void assertInitial(Context c) {
		assertSame(IdleTimer.getInstance(), c.getCurrentState());
		assertEquals(0, c.getMemTimer());
		assertEquals(0, c.getTimer());
		assertFalse(c.isRinging());
		assertEquals(0, c.getTotalTime());
		assertEquals(0, c.getLapTime());
		assertSame(IdleTimer.getInstance(), c.getTimerHistory());
		assertSame(ResetStopwatch.getInstance(), c.getStopwatchHistory());
	}

	@Test
	void testInitialConfiguration() {
		assertInitial(new Context());
	}

	@Test
	void testNewContextStartsFreshAfterAnotherContextWasUsed() {
		Context used = new Context();
		goToRingingTimer(used);
		used.left(); // stopwatch mode
		used.up();
		used.tick();
		used.up(); // LaptimeStopwatch, with totalTime = 1 and lapTime = 1
		// without any reset, a new context starts in its initial configuration
		assertInitial(new Context());
	}

	@Test
	void testTimerVariablesAreIndependent() {
		Context c1 = new Context();
		Context c2 = new Context();
		c1.right();
		c1.tick();
		c1.tick(); // memTimer = 2 in c1
		assertEquals(2, c1.getMemTimer());
		assertEquals(0, c2.getMemTimer());
		goToRingingTimer(c2);
		assertTrue(c2.isRinging());
		assertFalse(c1.isRinging());
	}

	@Test
	void testStopwatchVariablesAreIndependent() {
		Context c1 = new Context();
		Context c2 = new Context();
		c1.left();
		c1.up(); // RunningStopwatch in c1
		c2.left();
		c2.up(); // RunningStopwatch in c2
		c1.tick();
		c1.tick();
		c2.tick();
		assertEquals(2, c1.getTotalTime());
		assertEquals(1, c2.getTotalTime());
	}

	@Test
	void testHistoryStatesAreIndependent() {
		Context c1 = new Context();
		Context c2 = new Context();
		c1.left();
		c1.up(); // RunningStopwatch in c1
		c1.left(); // back to timer mode: c1 remembers RunningStopwatch
		c2.left(); // c2 has never been in stopwatch mode, so it starts in ResetStopwatch
		assertSame(ResetStopwatch.getInstance(), c2.getCurrentState());
		c1.left();
		assertSame(RunningStopwatch.getInstance(), c1.getCurrentState());
	}

	@Test
	void testLapTimeoutsAreIndependent() {
		Context c1 = new Context();
		Context c2 = new Context();
		for (Context c : new Context[] {c1, c2}) {
			c.left();
			c.up();
			c.up(); // LaptimeStopwatch
		}
		for (int i = 0; i < 4; i++) {
			c1.tick();
		}
		c2.tick();
		c1.tick(); // c1 reaches its timeout of 5 ticks, c2 has only ticked twice
		assertSame(RunningStopwatch.getInstance(), c1.getCurrentState());
		assertSame(LaptimeStopwatch.getInstance(), c2.getCurrentState());
	}

}
