package states.timer;

import states.ClockState;
import states.Context;

// display decreasing values starting from memTimer counting down to 0
public final class RunningTimer extends ActiveTimer {

    // use Singleton design pattern
    private static final RunningTimer INSTANCE = new RunningTimer();
    private RunningTimer() {} // make constructor invisible to clients
    public static RunningTimer getInstance() { return INSTANCE; }

    @Override
    public ClockState up(Context c) {
        return transition(c, PausedTimer.getInstance());
    }
    @Override
    public String getUpText() { return "pause"; }

    // the right transition to IdleTimer is inherited from ActiveTimer,
    // but in this state its button is labelled "stop" instead of "reset"
    @Override
    public String getRightText() { return "stop"; }

    @Override
    protected ClockState doIt(Context c) {
        c.setTimer(c.getTimer() - 1); // decrement timer after every tick
        if (c.getTimer() <= 0) { return transition(c, RingingTimer.getInstance()); }
        else { return this; }
    }

    @Override
    public String getDisplayString(Context c) {
        return "timer = " + c.getTimer();
    }

}
