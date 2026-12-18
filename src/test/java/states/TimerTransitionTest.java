package states;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static states.ContextHelpers.*;

import states.stopwatch.*;
import states.timer.*;

/* Tests for each transition and action of the Timer composite state,
 * executed through the events of the Context.
 */
class TimerTransitionTest {

	private Context c;

	@BeforeEach
	void setup() {
		c = new Context();
	}

	// ---------- SetTimer ----------

	@Test
	void testSetTimerTickIncrementsMemTimer() {
		c.right();
		c.tick();
		c.tick();
		assertSame(SetTimer.Instance(), c.currentState);
		assertEquals(2, c.getMemTimer());
	}

	@Test
	void testSetTimerUpIncrementsMemTimerBy5() {
		c.right();
		c.up();
		c.up();
		assertSame(SetTimer.Instance(), c.currentState);
		assertEquals(10, c.getMemTimer());
	}

	@Test
	void testSetTimerLeftResetsMemTimerWithoutChangingMode() {
		// "inner first" semantics: in SetTimer, left resets memTimer instead of changing the mode
		c.right();
		c.up();
		c.left();
		assertSame(SetTimer.Instance(), c.currentState);
		assertEquals(0, c.getMemTimer());
	}

	@Test
	void testSetTimerRightReturnsToIdleTimer() {
		setMemTimer(c, 3);
		assertEquals(0, c.getTimer());
	}

	// ---------- IdleTimer ----------

	@Test
	void testIdleTimerRightGoesToSetTimer() {
		c.right();
		assertSame(SetTimer.Instance(), c.currentState);
	}

	@Test
	void testIdleTimerUpWithoutMemTimerHasNoEffect() {
		// the timer can only start running if memTimer > 0
		c.up();
		assertSame(IdleTimer.Instance(), c.currentState);
		assertEquals(0, c.getTimer());
	}

	@Test
	void testIdleTimerTickHasNoEffect() {
		setMemTimer(c, 2);
		c.tick();
		assertSame(IdleTimer.Instance(), c.currentState);
		assertEquals(2, c.getMemTimer());
		assertEquals(0, c.getTimer());
	}

	@Test
	void testIdleTimerUpStartsRunningTimerWithMemTimer() {
		setMemTimer(c, 3);
		c.up();
		assertSame(RunningTimer.Instance(), c.currentState);
		assertEquals(3, c.getTimer());
		assertEquals(3, c.getMemTimer());
	}

	// ---------- RunningTimer ----------

	@Test
	void testRunningTimerTickDecrementsTimer() {
		setMemTimer(c, 3);
		c.up();
		c.tick();
		assertSame(RunningTimer.Instance(), c.currentState);
		assertEquals(2, c.getTimer());
		assertEquals(3, c.getMemTimer()); // memTimer remains unchanged
	}

	@Test
	void testRunningTimerRingsWhenTimerReachesZero() {
		setMemTimer(c, 2);
		c.up();
		c.tick();
		assertSame(RunningTimer.Instance(), c.currentState);
		c.tick();
		assertSame(RingingTimer.Instance(), c.currentState);
		assertEquals(0, c.getTimer());
	}

	@Test
	void testRunningTimerUpPausesTimer() {
		setMemTimer(c, 3);
		c.up();
		c.up();
		assertSame(PausedTimer.Instance(), c.currentState);
	}

	@Test
	void testRunningTimerRightStopsTimer() {
		setMemTimer(c, 3);
		c.up();
		c.tick();
		c.right();
		assertSame(IdleTimer.Instance(), c.currentState);
		assertEquals(3, c.getMemTimer()); // memTimer is remembered
	}

	@Test
	void testActiveTimerRightResetsTimerToMemTimer() {
		// T_Active --C.right / C.timer = C.memTimer--> Idle
		setMemTimer(c, 3);
		c.up();
		c.tick(); // RunningTimer with timer = 2
		c.right();
		assertSame(IdleTimer.Instance(), c.currentState);
		assertEquals(3, c.getTimer());
		c.up();
		c.tick();
		c.tick();
		c.tick(); // timer = 0, so the timer is ringing
		assertSame(RingingTimer.Instance(), c.currentState);
		c.right();
		assertEquals(3, c.getTimer());
	}

	// ---------- PausedTimer ----------

	@Test
	void testPausedTimerTickHasNoEffect() {
		setMemTimer(c, 3);
		c.up();
		c.tick();
		c.up(); // pause with timer = 2
		c.tick();
		c.tick();
		assertSame(PausedTimer.Instance(), c.currentState);
		assertEquals(2, c.getTimer());
	}

	@Test
	void testPausedTimerUpContinuesRunning() {
		setMemTimer(c, 3);
		c.up();
		c.up();
		c.up();
		assertSame(RunningTimer.Instance(), c.currentState);
	}

	@Test
	void testPausedTimerRightResetsToIdleTimer() {
		setMemTimer(c, 3);
		c.up();
		c.up();
		c.right();
		assertSame(IdleTimer.Instance(), c.currentState);
	}

	// ---------- the Timer composite state ----------

	@Test
	void testInitialSubstates() {
		// the Instance() of a composite state is its initial substate
		assertSame(IdleTimer.Instance(), AbstractTimer.Instance());
		assertSame(RunningTimer.Instance(), ActiveTimer.Instance());
	}

	@Test
	void testAllTimerStatesAreSingletons() {
		// Singleton design pattern: each state has exactly one instance, shared by all contexts
		assertSame(IdleTimer.Instance(), IdleTimer.Instance());
		assertSame(SetTimer.Instance(), SetTimer.Instance());
		assertSame(RunningTimer.Instance(), RunningTimer.Instance());
		assertSame(PausedTimer.Instance(), PausedTimer.Instance());
		assertSame(RingingTimer.Instance(), RingingTimer.Instance());
	}

	@Test
	void testHistoryRemembersActiveTimerSubstate() {
		setMemTimer(c, 3);
		c.up();
		c.tick(); // RunningTimer with timer = 2
		c.left(); // go to stopwatch mode
		assertEquals(Mode.stopwatch, c.currentState.getMode());
		c.tick(); // ticks in stopwatch mode do not affect the timer
		c.left(); // back to timer mode, through the history state
		assertSame(RunningTimer.Instance(), c.currentState);
		assertEquals(2, c.getTimer());
	}

	@Test
	void testAllTimerStatesHaveTimerMode() {
		for (AbstractTimer state : new AbstractTimer[] {IdleTimer.Instance(), SetTimer.Instance(),
				RunningTimer.Instance(), PausedTimer.Instance(), RingingTimer.Instance()}) {
			assertEquals(Mode.timer, state.getMode(), state.getClass().getSimpleName());
		}
	}

}
