package states;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import states.stopwatch.*;
import states.timer.*;

class ScenarioTest {

	Context c;
	
    @BeforeEach
	void setup() {
    	c = new Context();
    }
    
  //This is more a kind of integration test than a real unit test	
  @Test
  void completeScenario() {
	  assertEquals(IdleTimer.getInstance(),c.getCurrentState());
	  assertEquals(0,c.getMemTimer());
	  
	  c.right(); // start incrementing the memTimer variable
	  c.tick();
	  assertSame(SetTimer.getInstance(),c.getCurrentState());
	  assertEquals(1,c.getMemTimer());
	  assertEquals(0,c.getTimer());

	  c.tick();
	  assertEquals(2,c.getMemTimer());
	  assertEquals(0,c.getTimer());

	  c.right(); // stop incrementing the memTimer variable
	  c.tick();
	  assertEquals(2,c.getMemTimer());
	  assertEquals(0,c.getTimer());
	  
	  c.up(); // start running the timer
	  assertEquals(2, c.getTimer(),"value of timer ");
	  c.tick();
	  assertEquals(2, c.getMemTimer(),"value of memTimer ");
	  assertEquals(1, c.getTimer(),"value of timer ");
	  
	  
	  c.up(); // pause the timer
	  c.tick();
	  assertSame(PausedTimer.getInstance(), c.getCurrentState());
	  assertEquals(2, c.getMemTimer(),"value of memTimer ");
	  assertEquals(1, c.getTimer(),"value of timer ");
	  
	  c.left(); // go to stopwatch mode
	  c.tick();
	  assertSame(ResetStopwatch.getInstance(), c.getCurrentState());
	  assertEquals(0, c.getTotalTime(),"value of totalTime ");
	  assertEquals(0, c.getLapTime(),"value of lapTime ");
	  
	  c.up(); //start running the stopwatch
	  c.tick();
	  assertSame(RunningStopwatch.getInstance(), c.getCurrentState());
	  assertEquals(1, c.getTotalTime(),"value of totalTime ");
	  assertEquals(0, c.getLapTime(),"value of lapTime ");
	 
	  c.up(); // record stopwatch laptime
	  c.tick();
	  assertSame(LaptimeStopwatch.getInstance(), c.getCurrentState());
	  assertEquals(2, c.getTotalTime(),"value of totalTime ");
	  assertEquals(1, c.getLapTime(),"value of lapTime ");

	  c.left(); // go back to timer mode (remembering history state)
	  c.tick();
	  assertSame(PausedTimer.getInstance(), c.getCurrentState());
	  assertEquals(2, c.getMemTimer(),"value of memTimer ");
	  assertEquals(1, c.getTimer(),"value of timer ");
	  
	  c.up(); // continue running timer
	  assertSame(RunningTimer.getInstance(), c.getCurrentState());
	  c.tick();
	  //automatic switch to ringing timer since timer has reached 0...
	  assertSame(RingingTimer.getInstance(), c.getCurrentState());
	  assertEquals(2, c.getMemTimer(),"value of memTimer ");
	  assertEquals(0, c.getTimer(),"value of timer ");
	  
	  c.right(); // return to idle timer state
	  c.tick();
	  assertSame(IdleTimer.getInstance(), c.getCurrentState());
	  assertEquals(2, c.getMemTimer(),"value of memTimer ");
	  assertEquals(2, c.getTimer(),"value of timer "); // reset to memTimer when leaving T_Active
	  }

}
