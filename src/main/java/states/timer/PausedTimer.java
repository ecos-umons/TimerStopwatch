package states.timer;

import states.ClockState;
import states.Context;

public final class PausedTimer extends ActiveTimer {

    // use Singleton design pattern
    private static final PausedTimer INSTANCE = new PausedTimer();
    private PausedTimer() {} // make constructor invisible to clients
    public static PausedTimer getInstance() { return INSTANCE; }

    @Override
    public ClockState up(Context c) {
        return transition(c, RunningTimer.getInstance());
    }
    @Override
    public String getUpText() { return "run"; }

    @Override
    public String getDisplayString(Context c) {
        // display a fixed value here (since we are in pause mode we do not decrement the timer)
        return "timer = " + c.getTimer();
    }

}
