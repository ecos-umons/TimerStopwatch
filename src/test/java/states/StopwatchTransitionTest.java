package states;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.stopwatch.*;

/* Tests for each transition and action of the Stopwatch composite state,
 * executed through the events of the Context.
 */
class StopwatchTransitionTest {

	private Context c;

	@BeforeEach
	void setup() {
		c = new Context();
		c.left(); // go to stopwatch mode
		assertSame(ResetStopwatch.getInstance(), c.getCurrentState());
	}

	// ---------- ResetStopwatch ----------

	@Test
	void testResetStopwatchTickHasNoEffect() {
		c.tick();
		assertSame(ResetStopwatch.getInstance(), c.getCurrentState());
		assertEquals(0, c.getTotalTime());
	}

	@Test
	void testResetStopwatchUpStartsRunning() {
		c.up();
		assertSame(RunningStopwatch.getInstance(), c.getCurrentState());
	}

	@Test
	void testUnusedButtonsHaveUnusedLabel() {
		// buttons without effect show the label ClockState.UNUSED, which ConsoleUI uses to hide them
		assertEquals(ClockState.UNUSED, c.getRightText()); // ResetStopwatch
		c.up();
		c.up(); // LaptimeStopwatch
		assertEquals(ClockState.UNUSED, c.getRightText());
	}

	@Test
	void testResetStopwatchRightHasNoEffect() {
		c.right();
		assertSame(ResetStopwatch.getInstance(), c.getCurrentState());
	}

	// ---------- RunningStopwatch ----------

	@Test
	void testRunningStopwatchTickIncrementsTotalTime() {
		c.up();
		c.tick();
		c.tick();
		assertEquals(2, c.getTotalTime());
		assertEquals(0, c.getLapTime());
	}

	@Test
	void testRunningStopwatchRightResetsTimes() {
		c.up();
		c.tick();
		c.up(); // LaptimeStopwatch, with lapTime = 1
		c.up(); // back to RunningStopwatch
		c.tick();
		c.right();
		assertSame(ResetStopwatch.getInstance(), c.getCurrentState());
		assertEquals(0, c.getTotalTime());
		assertEquals(0, c.getLapTime());
	}

	@Test
	void testRunningStopwatchUpRecordsLapTime() {
		c.up();
		c.tick();
		c.tick();
		c.up();
		assertSame(LaptimeStopwatch.getInstance(), c.getCurrentState());
		assertEquals(2, c.getLapTime());
	}

	// ---------- LaptimeStopwatch ----------

	@Test
	void testLaptimeStopwatchTickContinuesTotalTime() {
		c.up();
		c.tick();
		c.up(); // lapTime = 1
		c.tick();
		c.tick();
		assertSame(LaptimeStopwatch.getInstance(), c.getCurrentState());
		assertEquals(3, c.getTotalTime());
		assertEquals(1, c.getLapTime()); // the lap time remains displayed
		assertEquals("lapTime = 1", c.getDisplayText());
	}

	@Test
	void testLaptimeStopwatchUpReturnsToRunning() {
		c.up();
		c.up();
		c.up();
		assertSame(RunningStopwatch.getInstance(), c.getCurrentState());
	}

	@Test
	void testLaptimeStopwatchReturnsToRunningAfter5Ticks() {
		c.up();
		c.up(); // LaptimeStopwatch
		for (int i = 0; i < 4; i++) {
			c.tick();
		}
		assertSame(LaptimeStopwatch.getInstance(), c.getCurrentState());
		c.tick();
		assertSame(RunningStopwatch.getInstance(), c.getCurrentState());
		assertEquals(5, c.getTotalTime());
	}

	@Test
	void testLaptimeTimeoutRestartsOnEachEntry() {
		c.up();
		c.up(); // LaptimeStopwatch
		c.tick();
		c.tick();
		c.up(); // back to RunningStopwatch before the timeout
		c.up(); // LaptimeStopwatch again: the timeout starts again from 5
		for (int i = 0; i < 4; i++) {
			c.tick();
		}
		assertSame(LaptimeStopwatch.getInstance(), c.getCurrentState());
		c.tick();
		assertSame(RunningStopwatch.getInstance(), c.getCurrentState());
	}

	@Test
	void testLapTimeKeptWhenReturningThroughHistory() {
		// the lap time is recorded by the transition RunningStopwatch --up--> LaptimeStopwatch,
		// so it is not changed when LaptimeStopwatch is re-entered through the history state
		c.up();
		c.tick();
		c.tick();
		c.up(); // LaptimeStopwatch, with lapTime = 2
		c.tick(); // totalTime = 3, while lapTime = 2 remains displayed
		c.left(); // go to timer mode
		c.left(); // back to stopwatch mode, through the history state
		assertSame(LaptimeStopwatch.getInstance(), c.getCurrentState());
		assertEquals(2, c.getLapTime());
		assertEquals(3, c.getTotalTime());
	}

	@Test
	void testLaptimeStopwatchRightHasNoEffect() {
		c.up();
		c.up();
		c.right();
		assertSame(LaptimeStopwatch.getInstance(), c.getCurrentState());
	}

	// ---------- the Stopwatch composite state ----------

	@Test
	void testInitialSubstates() {
		// the getInstance() of a composite state is its initial substate
		assertSame(ResetStopwatch.getInstance(), AbstractStopwatch.getInstance());
		assertSame(RunningStopwatch.getInstance(), ActiveStopwatch.getInstance());
	}

	@Test
	void testAllStopwatchStatesAreSingletons() {
		// Singleton design pattern: each state has exactly one instance, shared by all contexts
		assertSame(ResetStopwatch.getInstance(), ResetStopwatch.getInstance());
		assertSame(RunningStopwatch.getInstance(), RunningStopwatch.getInstance());
		assertSame(LaptimeStopwatch.getInstance(), LaptimeStopwatch.getInstance());
	}

	@Test
	void testHistoryRemembersActiveStopwatchSubstate() {
		c.up();
		c.tick();
		c.tick(); // RunningStopwatch with totalTime = 2
		c.left(); // go to timer mode
		assertEquals(Mode.timer, c.getCurrentState().getMode());
		c.tick(); // ticks in timer mode do not affect the stopwatch
		c.left(); // back to stopwatch mode, through the history state
		assertSame(RunningStopwatch.getInstance(), c.getCurrentState());
		assertEquals(2, c.getTotalTime());
	}

	@Test
	void testAllStopwatchStatesHaveStopwatchMode() {
		for (AbstractStopwatch state : new AbstractStopwatch[] {ResetStopwatch.getInstance(),
				RunningStopwatch.getInstance(), LaptimeStopwatch.getInstance()}) {
			assertEquals(Mode.stopwatch, state.getMode(), state.getClass().getSimpleName());
		}
	}

}
