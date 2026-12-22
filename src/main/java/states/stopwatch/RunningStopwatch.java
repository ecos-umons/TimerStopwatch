package states.stopwatch;

import states.ClockState;
import states.Context;

public final class RunningStopwatch extends ActiveStopwatch {

    // use Singleton design pattern
    private static final RunningStopwatch INSTANCE = new RunningStopwatch();
    private RunningStopwatch() {} // make constructor invisible to clients
    public static RunningStopwatch getInstance() { return INSTANCE; }

    @Override
    public ClockState up(Context c) {
        c.setLapTime(c.getTotalTime()); // the action of the transition records the lap time
        return transition(c, LaptimeStopwatch.getInstance());
    }
    @Override
    public String getUpText() { return "split"; }

    @Override
    public ClockState right(Context c) {
        return transition(c, ResetStopwatch.getInstance());
    }
    @Override
    public String getRightText() { return "reset"; }

    @Override
    protected ClockState doIt(Context c) {
        c.setTotalTime(c.getTotalTime() + 1);
        return this;
    }

    @Override
    public String getDisplayString(Context c) {
        return "totalTime = " + c.getTotalTime();
    }

}
