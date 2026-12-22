package states.stopwatch;

import states.*;

// Stopwatch is a composite statechart
// Subclasses of Stopwatch correspond to the states contained in the composite
public abstract class AbstractStopwatch extends ClockState {

    // This is a composite state, so its getInstance() is its initial substate ResetStopwatch
    public static AbstractStopwatch getInstance() {
        return ResetStopwatch.getInstance();
    }

    @Override
    public ClockState left(Context c) {
        // when leaving the Stopwatch composite state (through outgoing transition "left")
        // we record the history (i.e., the state "this" we are currently in)
        // before exiting the Stopwatch STM
        c.setStopwatchHistory(this);
        // go to the history state of the Timer STM
        return transition(c, c.getTimerHistory());
    }

    @Override
    public Mode getMode() {
        return Mode.stopwatch;
    }

}
