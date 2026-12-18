package states;

import states.stopwatch.AbstractStopwatch;
import states.stopwatch.ResetStopwatch;
import states.timer.AbstractTimer;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class StopwatchTests {

	private Context context;
	private ClockState current, newState;

	@BeforeEach
	void setup() {
        context = new Context(); // create the state machine context
        context.currentState = AbstractStopwatch.Instance();
	}
		
	@org.junit.jupiter.api.Test
	void testInitialState() {
		//context.tick(); //no tick() needed for this test;
		/* When initialising the context (see setup() method above)
		 * its currentState will be inialised with the initial state
		 * of timer, i.e. the IdleTimer state.
		 */
		current = context.currentState;
		
	    assertEquals(Mode.stopwatch, current.getMode());
	    assertSame(ResetStopwatch.Instance(), current);
	    assertEquals(0, context.getTotalTime(),"For the value of totalTime we ");
	    assertEquals(0, context.getLapTime(),"For the value of lapTime we ");
	}

	@org.junit.jupiter.api.Test
	void testInitialAbstractStopwatch() {
		// The initial state of composite state AbstractStopwatch should be ResetStopwatch
		assertSame(AbstractStopwatch.Instance(), ResetStopwatch.Instance());
	}
	
	@Test
	void testHistoryState() {
		current = AbstractStopwatch.Instance();
		// after processing the left() event, we should arrive in the initial state of AbstractStopwatch
		newState = current.left(context);
		assertEquals(AbstractTimer.Instance(), newState);
		/* after another occurrence of the left() event, we should return to the original state
		 * because we used history states		
		 */
		assertEquals(current, newState.left(context));
	}

}
