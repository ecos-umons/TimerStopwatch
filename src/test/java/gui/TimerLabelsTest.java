package gui;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.timer.*;

class TimerLabelsTest extends AbstractGUITest {

	// check that the GUI shows the button labels of the given current state
	void assertTimerLabels(AbstractTimer state) {
		assertSame(state, c.getCurrentState());
		String stateName = state.getClass().getSimpleName();
		g.updateUI(c);
		assertEquals(g.getLeftButton().getText(),c.getLeftText(),"button 1 for state " + stateName);
		assertEquals(g.getUpButton().getText(),c.getUpText(),"button 2 for state " + stateName);
		assertEquals(g.getRightButton().getText(),c.getRightText(),"button 3 for state " + stateName);
	}
	@Test
	void testIdleTimerLabels() {
		// visit all timer states through events, and check their button labels
		assertTimerLabels(IdleTimer.getInstance());
		c.right();
		assertTimerLabels(SetTimer.getInstance());
		c.tick(); // memTimer = 1
		c.right();
		c.up();
		assertTimerLabels(RunningTimer.getInstance());
		c.up();
		assertTimerLabels(PausedTimer.getInstance());
		c.up();
		c.tick(); // timer = 0
		assertTimerLabels(RingingTimer.getInstance());
	}

   @Test
   void testTimerButtonLabels1() {
		g.updateUI(c);
		assertEquals("change mode",g.getLeftButton().getText());
		assertEquals("run",g.getUpButton().getText());
		assertEquals("set",g.getRightButton().getText());
		assertEquals("IdleTimer",g.getStateLabel().getText());
		assertEquals("timer",g.getModeLabel().getText());
		assertEquals("memTimer = 0",g.getDisplayLabel().getText());
	}

	@Test
	void testTimerButtonLabels2() {
		c.right(); //simulate clicking on the left button
		g.updateUI(c); //apply the effect on the user interface
		assertEquals("reset",g.getLeftButton().getText());
		assertEquals("inc 5",g.getUpButton().getText());
		assertEquals("done",g.getRightButton().getText());
		assertEquals("SetTimer",g.getStateLabel().getText());
		assertEquals("timer",g.getModeLabel().getText());
		assertEquals("memTimer = 0",g.getDisplayLabel().getText());
	}

	@Test
	void testStopwatchButtonLabels1() {
		c.left(); //simulate clicking on the left button
		g.updateUI(c); //apply the effect on the user interface
		assertEquals("change mode",g.getLeftButton().getText());
		assertEquals("run",g.getUpButton().getText());
		assertEquals("(unused)",g.getRightButton().getText());
	}

	@Test
	void testStopwatchButtonLabels2() {
		c.left(); //simulate clicking on the left button
		c.up(); //simulate clicking on the right button
		g.updateUI(c); //apply the effect on the user interface
		assertEquals("change mode",g.getLeftButton().getText());
		assertEquals("split",g.getUpButton().getText());
		assertEquals("reset",g.getRightButton().getText());
	}


}
