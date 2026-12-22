package gui;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class StopwatchLabelsTest extends AbstractGUITest {

    @Test
	void testStopwatch1() {
    	c.left(); //simulate clicking on the left button
    	g.updateUI(c); //apply the effect on the user interface
    	assertEquals("change mode",g.getLeftButton().getText());     
    	assertEquals("run",g.getUpButton().getText());
    	assertEquals("(unused)",g.getRightButton().getText());
    	assertEquals("totalTime = 0",g.getDisplayLabel().getText());
    	assertEquals("stopwatch",g.getModeLabel().getText());
    	assertEquals("ResetStopwatch",g.getStateLabel().getText());
    }

    @Test
	void testStopwatch2() {
    	c.left(); //simulate clicking on the left button
    	c.up(); //simulate clicking on the right button
    	g.updateUI(c); //apply the effect on the user interface
    	assertEquals("change mode",g.getLeftButton().getText());     
    	assertEquals("split",g.getUpButton().getText());
    	assertEquals("reset",g.getRightButton().getText());
    	assertEquals("totalTime = 0",g.getDisplayLabel().getText());
    	assertEquals("stopwatch",g.getModeLabel().getText());
    	assertEquals("RunningStopwatch",g.getStateLabel().getText());
    }

}
