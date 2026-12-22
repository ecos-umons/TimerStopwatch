package states.timer;

import states.ClockState;
import states.Context;

public final class IdleTimer extends AbstractTimer {

    // use Singleton design pattern
    private static final IdleTimer INSTANCE = new IdleTimer();
    private IdleTimer() {} // make constructor invisible to clients
    public static IdleTimer getInstance() { return INSTANCE; }

    @Override
    public ClockState up(Context c) {
        if (c.getMemTimer() > 0) {
            c.setTimer(c.getMemTimer());
            return transition(c, ActiveTimer.getInstance());
        }
        else { return this; }
    }
    @Override
    public String getUpText() { return "run"; }

    @Override
    public ClockState right(Context c) {
        return transition(c, SetTimer.getInstance());
    }
    @Override
    public String getRightText() { return "set"; }

    @Override
    public String getDisplayString(Context c) {
        return "memTimer = " + c.getMemTimer();
    }

}
