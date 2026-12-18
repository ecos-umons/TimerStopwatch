package states.timer;

import states.ClockState;
import states.Context;

public class IdleTimer extends AbstractTimer {

    // use Singleton design pattern
    private IdleTimer() {} // make constructor invisible to clients
    private static IdleTimer instance = null;
    public static IdleTimer Instance() {
        if (instance == null) instance = new IdleTimer();
        return instance;
    }

    @Override
    public ClockState up(Context c) {
        if (c.getMemTimer() > 0) {
            c.setTimer(c.getMemTimer());
            return transition(c, ActiveTimer.Instance());
        }
        else { return this; }
    }
    @Override
    public String getUpText() { return "run"; }

    @Override
    public ClockState right(Context c) {
        return transition(c, SetTimer.Instance());
    }
    @Override
    public String getRightText() { return "set"; }

    @Override
    public String getDisplayString(Context c) {
        return "memTimer = " + c.getMemTimer();
    }

}
