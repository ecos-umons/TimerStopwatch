package states.stopwatch;

import states.ClockState;
import states.Context;

public final class ResetStopwatch extends AbstractStopwatch {

    // use Singleton design pattern
    private static final ResetStopwatch INSTANCE = new ResetStopwatch();
    private ResetStopwatch() {} // make constructor invisible to clients
    public static ResetStopwatch getInstance() { return INSTANCE; }

    @Override
    public ClockState up(Context c) {
        return transition(c, ActiveStopwatch.getInstance());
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
