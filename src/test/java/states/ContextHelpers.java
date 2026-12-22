package states;

import static org.junit.jupiter.api.Assertions.*;

import states.timer.*;

/* Sequences of events that are used by several test classes
 * to bring a context into a specific configuration.
 */
public final class ContextHelpers {

	private ContextHelpers() {} // only static methods

	// starting from IdleTimer with memTimer = 0, set memTimer to the given value
	// through the SetTimer state, and return to IdleTimer
	public static void setMemTimer(Context c, int value) {
		assertSame(IdleTimer.getInstance(), c.getCurrentState());
		c.right(); // IdleTimer --right--> SetTimer
		for (int i = 0; i < value; i++) {
			c.tick(); // memTimer is incremented on each tick
		}
		c.right(); // SetTimer --right--> IdleTimer
		assertSame(IdleTimer.getInstance(), c.getCurrentState());
		assertEquals(value, c.getMemTimer());
	}

	// bring the timer from IdleTimer into the RingingTimer state
	public static void goToRingingTimer(Context c) {
		setMemTimer(c, 1);
		c.up();   // IdleTimer --up--> RunningTimer, with timer = 1
		c.tick(); // timer = 0, so RunningTimer --> RingingTimer
		assertSame(RingingTimer.getInstance(), c.getCurrentState());
	}

}
