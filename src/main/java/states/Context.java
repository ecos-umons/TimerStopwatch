package states;

import states.stopwatch.AbstractStopwatch;
import states.timer.AbstractTimer;

/* The context of the statechart: it keeps track of the current state,
 * and stores the variables of the statechart (as in the interface C of the statechart model)
 * and the history states of the Timer and Stopwatch composite states.
 * Each new context starts in the initial configuration, independently of all other contexts.
 */
public class Context implements EventListener {

    // DELIBERATE PMD VIOLATION to test the code scanning dashboard -- do not merge
    public int debugCounter;

    private ClockState currentState;

    // the variables of the Timer composite state
    private int memTimer = 0;
    private int timer = 0;
    private boolean ring = false;

    // the variables of the Stopwatch composite state
    private int totalTime = 0;
    private int lapTime = 0;
    private int lapTimeout = 0; // number of ticks before LaptimeStopwatch returns to RunningStopwatch

    // the history states of the Timer and Stopwatch composite states
    private AbstractTimer timerHistory;
    private AbstractStopwatch stopwatchHistory;

    public Context() {
        currentState = AbstractTimer.getInstance(); // set initial state
        timerHistory = AbstractTimer.getInstance(); // set history state of Timer composite statechart
        stopwatchHistory = AbstractStopwatch.getInstance(); // set history state of Stopwatch composite statechart
    }

    // the events, which are forwarded to the current state
    @Override
    public void left() { currentState = currentState.left(this); }
    @Override
    public void up() { currentState = currentState.up(this); }
    @Override
    public void right() { currentState = currentState.right(this); }

    public void tick() { currentState = currentState.doIt(this); }

    public ClockState getCurrentState() {
        return currentState;
    }

    // the information shown by the user interfaces
    public String getDisplayText() {
        return currentState.getDisplayString(this);
    }

    public String getStateText() {
        return currentState.getClass().getSimpleName(); // uses Java reflection mechanism
    }

    public String getModeText() {
        return currentState.getMode().name();
    }

    public String getLeftText() {
        return currentState.getLeftText();
    }

    public String getUpText() {
        return currentState.getUpText();
    }

    public String getRightText() {
        return currentState.getRightText();
    }

    public boolean isRinging() {
        return ring;
    }

    // getters and setters of the variables, used by the states
    public int getMemTimer() { return memTimer; }
    public void setMemTimer(int memTimer) { this.memTimer = memTimer; }

    public int getTimer() { return timer; }
    public void setTimer(int timer) { this.timer = timer; }

    public void setRing(boolean ring) { this.ring = ring; }

    public int getTotalTime() { return totalTime; }
    public void setTotalTime(int totalTime) { this.totalTime = totalTime; }

    public int getLapTime() { return lapTime; }
    public void setLapTime(int lapTime) { this.lapTime = lapTime; }

    public int getLapTimeout() { return lapTimeout; }
    public void setLapTimeout(int lapTimeout) { this.lapTimeout = lapTimeout; }

    public AbstractTimer getTimerHistory() { return timerHistory; }
    public void setTimerHistory(AbstractTimer timerHistory) { this.timerHistory = timerHistory; }

    public AbstractStopwatch getStopwatchHistory() { return stopwatchHistory; }
    public void setStopwatchHistory(AbstractStopwatch stopwatchHistory) { this.stopwatchHistory = stopwatchHistory; }

}
