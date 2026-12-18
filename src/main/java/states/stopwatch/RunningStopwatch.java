package states.stopwatch;

import states.ClockState;
import states.Context;

public class RunningStopwatch extends ActiveStopwatch {

    // use Singleton design pattern
    private RunningStopwatch() {} // make constructor invisible to clients
    private static RunningStopwatch instance = null;
    public static RunningStopwatch Instance() {
        if (instance == null) instance = new RunningStopwatch();
        return instance;
    }

    @Override
    public ClockState up(Context c) {
        return transition(c, LaptimeStopwatch.Instance());
    }
    @Override
    public String getUpText() { return "split"; }

    @Override
    public ClockState right(Context c) {
        return transition(c, ResetStopwatch.Instance());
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
