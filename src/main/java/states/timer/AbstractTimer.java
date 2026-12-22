package states.timer;

import states.*;

// Timer is a composite statechart
// Subclasses of Timer correspond to the states contained in the composite
public abstract class AbstractTimer extends ClockState {

    // This is a composite state, so its getInstance() is its initial substate IdleTimer
    public static AbstractTimer getInstance() {
        return IdleTimer.getInstance();
    }

    @Override
    public ClockState left(Context c) {
        // when leaving the Timer composite state (through outgoing transition "left")
        // we record the history (i.e., the state "this" we are currently in)
        // before exiting the Timer STM
        c.setTimerHistory(this);
        // go to the history state of the Stopwatch STM
        return transition(c, c.getStopwatchHistory());
    }

    @Override
    public Mode getMode() {
        return Mode.timer;
    }

}
