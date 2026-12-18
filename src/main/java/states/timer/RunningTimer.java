package states.timer;

import states.ClockState;
import states.Context;

// display decreasing values starting from memTimer counting down to 0
public class RunningTimer extends ActiveTimer {

    // use Singleton design pattern
    private RunningTimer() {} // make constructor invisible to clients
    private static RunningTimer instance = null;
    public static RunningTimer Instance() {
        if (instance == null) instance = new RunningTimer();
        return instance;
    }

    @Override
    public ClockState up(Context c) {
        return transition(c, PausedTimer.Instance());
    }
    @Override
    public String getUpText() { return "pause"; }

    @Override
    public ClockState right(Context c) {
        return transition(c, IdleTimer.Instance());
    }
    @Override
    public String getRightText() { return "stop"; }

    @Override
    protected ClockState doIt(Context c) {
        c.setTimer(c.getTimer() - 1); // decrement timer after every tick
        if (c.getTimer() <= 0) { return transition(c, RingingTimer.Instance()); }
        else { return this; }
    }

    @Override
    public String getDisplayString(Context c) {
        return "timer = " + c.getTimer();
    }

}
