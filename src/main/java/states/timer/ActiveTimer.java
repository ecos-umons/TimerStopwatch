package states.timer;

import states.ClockState;
import states.Context;

public abstract class ActiveTimer extends AbstractTimer {

    // This is a composite state, so its getInstance() is its initial substate RunningTimer
    public static ActiveTimer getInstance() {
        return RunningTimer.getInstance();
    }

    // the composite state has one outgoing transition
    // which will be inherited by all its substates
    @Override
    public ClockState right(Context c) {
        c.setTimer(c.getMemTimer()); // the action of the transition resets the timer
        return transition(c, IdleTimer.getInstance());
    }
    @Override
    public String getRightText() { return "reset"; }

}
