package gui;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.Context;
import states.stopwatch.AbstractStopwatch;
import states.timer.*;

/* The beep while the timer is ringing is produced by the user interface,
 * and not by the states of the state machine.
 * Each update of the user interface beeps once while the context is ringing.
 */
class TestRingingBeep {

	private Context c;
	private HeadlessGUI g;
	private int beeps;

	@BeforeEach
	void setup() {
		c = new Context();
		//before each test, reset the timer values to avoid interference between tests:
		AbstractTimer.resetInitialValues();
		AbstractStopwatch.resetInitialValues();
		beeps = 0;
		// a HeadlessGUI that counts its beeps instead of making a sound
		g = new HeadlessGUI(c) {
			@Override
			protected void beep() { beeps++; }
		};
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
	void testNoBeepWhenNotRinging() {
		g.updateUI(c);
		g.updateUI(c);
		assertEquals(0, beeps);
	}

	@Test
	void testBeepOnEachUpdateWhileRinging() {
		goToRingingTimer();
		g.updateUI(c);
		c.tick();
		g.updateUI(c);
		c.tick();
		g.updateUI(c);
		assertEquals(3, beeps);
	}

	@Test
	void testBeepingStopsAfterReset() {
		goToRingingTimer();
		g.updateUI(c);
		c.right(); // RingingTimer --right--> IdleTimer
		g.updateUI(c);
		g.updateUI(c);
		assertEquals(1, beeps);
	}

	@Test
	void testHeadlessGUIIsSilent() {
		// the default HeadlessGUI does not beep, so updating it while ringing has no effect
		HeadlessGUI silent = new HeadlessGUI(c);
		goToRingingTimer();
		assertDoesNotThrow(() -> silent.updateUI(c));
		assertEquals("Time's up !", silent.myText1.getText());
	}

}
