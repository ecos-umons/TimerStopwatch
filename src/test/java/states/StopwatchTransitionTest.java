package states;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.stopwatch.*;
import states.timer.*;

/* Tests for each transition and action of the Stopwatch composite state,
 * executed through the events of the Context.
 */
class StopwatchTransitionTest {

	private Context c;

	@BeforeEach
	void setup() {
		c = new Context();
		c.left(); // go to stopwatch mode
		assertSame(ResetStopwatch.Instance(), c.currentState);
	}

	// ---------- ResetStopwatch ----------

	@Test
	void testResetStopwatchTickHasNoEffect() {
		c.tick();
		assertSame(ResetStopwatch.Instance(), c.currentState);
		assertEquals(0, c.getTotalTime());
	}

	@Test
	void testResetStopwatchUpStartsRunning() {
		c.up();
		assertSame(RunningStopwatch.Instance(), c.currentState);
	}

	@Test
	void testResetStopwatchRightHasNoEffect() {
		c.right();
		assertSame(ResetStopwatch.Instance(), c.currentState);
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
		assertSame(ResetStopwatch.Instance(), c.currentState);
		assertEquals(0, c.getTotalTime());
		assertEquals(0, c.getLapTime());
	}

	@Test
	void testRunningStopwatchUpRecordsLapTime() {
		c.up();
		c.tick();
		c.tick();
		c.up();
		assertSame(LaptimeStopwatch.Instance(), c.currentState);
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
		assertSame(LaptimeStopwatch.Instance(), c.currentState);
		assertEquals(3, c.getTotalTime());
		assertEquals(1, c.getLapTime()); // the lap time remains displayed
		assertEquals("lapTime = 1", c.getDisplayText());
	}

	@Test
	void testLaptimeStopwatchUpReturnsToRunning() {
		c.up();
		c.up();
		c.up();
		assertSame(RunningStopwatch.Instance(), c.currentState);
	}

	@Test
	void testLaptimeStopwatchReturnsToRunningAfter5Ticks() {
		c.up();
		c.up(); // LaptimeStopwatch
		for (int i = 0; i < 4; i++) c.tick();
		assertSame(LaptimeStopwatch.Instance(), c.currentState);
		c.tick();
		assertSame(RunningStopwatch.Instance(), c.currentState);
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
		for (int i = 0; i < 4; i++) c.tick();
		assertSame(LaptimeStopwatch.Instance(), c.currentState);
		c.tick();
		assertSame(RunningStopwatch.Instance(), c.currentState);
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
		assertSame(LaptimeStopwatch.Instance(), c.currentState);
		assertEquals(2, c.getLapTime());
		assertEquals(3, c.getTotalTime());
	}

	@Test
	void testLaptimeStopwatchRightHasNoEffect() {
		c.up();
		c.up();
		c.right();
		assertSame(LaptimeStopwatch.Instance(), c.currentState);
	}

	// ---------- the Stopwatch composite state ----------

	@Test
	void testInitialSubstates() {
		// the Instance() of a composite state is its initial substate
		assertSame(ResetStopwatch.Instance(), AbstractStopwatch.Instance());
		assertSame(RunningStopwatch.Instance(), ActiveStopwatch.Instance());
	}

	@Test
	void testAllStopwatchStatesAreSingletons() {
		// Singleton design pattern: each state has exactly one instance, shared by all contexts
		assertSame(ResetStopwatch.Instance(), ResetStopwatch.Instance());
		assertSame(RunningStopwatch.Instance(), RunningStopwatch.Instance());
		assertSame(LaptimeStopwatch.Instance(), LaptimeStopwatch.Instance());
	}

	@Test
	void testHistoryRemembersActiveStopwatchSubstate() {
		c.up();
		c.tick();
		c.tick(); // RunningStopwatch with totalTime = 2
		c.left(); // go to timer mode
		assertEquals(Mode.timer, c.currentState.getMode());
		c.tick(); // ticks in timer mode do not affect the stopwatch
		c.left(); // back to stopwatch mode, through the history state
		assertSame(RunningStopwatch.Instance(), c.currentState);
		assertEquals(2, c.getTotalTime());
	}

	@Test
	void testAllStopwatchStatesHaveStopwatchMode() {
		for (AbstractStopwatch state : new AbstractStopwatch[] {ResetStopwatch.Instance(),
				RunningStopwatch.Instance(), LaptimeStopwatch.Instance()}) {
			assertEquals(Mode.stopwatch, state.getMode(), state.getClass().getSimpleName());
		}
	}

}
