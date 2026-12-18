package states.stopwatch;

import states.ClockState;
import states.Context;

public class ResetStopwatch extends AbstractStopwatch {

    // use Singleton design pattern
    private ResetStopwatch() {} // make constructor invisible to clients
    private static ResetStopwatch instance = null;
    public static ResetStopwatch Instance() {
        if (instance == null) instance = new ResetStopwatch();
        return instance;
    }

    @Override
    public ClockState up(Context c) {
        return transition(c, ActiveStopwatch.Instance());
    }
    @Override
    public String getUpText() { return "run"; }

    @Override
    protected void entry(Context c) {
        super.entry(c);
        c.setTotalTime(0);
        c.setLapTime(0);
    }

    @Override
    public String getDisplayString(Context c) {
        return "totalTime = " + c.getTotalTime();
    }

}
