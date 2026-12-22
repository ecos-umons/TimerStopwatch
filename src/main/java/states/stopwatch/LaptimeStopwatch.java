package states.stopwatch;

import states.ClockState;
import states.Context;

public final class LaptimeStopwatch extends ActiveStopwatch {

    // number of ticks after which we automatically return to the RunningStopwatch state
    // ("after 5 s" in the statechart, where 1 tick = 1 s)
    static final int LAP_TIMEOUT = 5;

    // use Singleton design pattern
    private static final LaptimeStopwatch INSTANCE = new LaptimeStopwatch();
    private LaptimeStopwatch() {} // make constructor invisible to clients
    public static LaptimeStopwatch getInstance() { return INSTANCE; }

    @Override
    public ClockState up(Context c) {
        return transition(c, RunningStopwatch.getInstance());
    }
    @Override
    public String getUpText() { return "unsplit"; }

    @Override
    protected void entry(Context c) {
        super.entry(c);
        c.setLapTimeout(LAP_TIMEOUT); // the timeout restarts on each entry, also through the history state
    }

    @Override
    protected ClockState doIt(Context c) {
        c.setTotalTime(c.getTotalTime() + 1); // continue incrementing totalTime while displaying lapTime
        c.setLapTimeout(c.getLapTimeout() - 1);
        if (c.getLapTimeout() == 0) { return transition(c, RunningStopwatch.getInstance()); }
        else { return this; }
    }

    @Override
    public String getDisplayString(Context c) {
        return "lapTime = " + c.getLapTime();
    }

}
