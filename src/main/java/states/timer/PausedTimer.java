package states.timer;

import states.ClockState;
import states.Context;

public class PausedTimer extends ActiveTimer {

    // use Singleton design pattern
    private PausedTimer() {} // make constructor invisible to clients
    private static PausedTimer instance = null;
    public static PausedTimer Instance() {
        if (instance == null) instance = new PausedTimer();
        return instance;
    }

    @Override
    public ClockState up(Context c) {
        return transition(c, RunningTimer.Instance());
    }
    @Override
    public String getUpText() { return "run"; }

    @Override
    public String getDisplayString(Context c) {
        // display a fixed value here (since we are in pause mode we do not decrement the timer)
        return "timer = " + c.getTimer();
    }

}
