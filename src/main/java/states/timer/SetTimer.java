package states.timer;

import states.ClockState;
import states.Context;

public final class SetTimer extends AbstractTimer {

    // use Singleton design pattern
    private static final SetTimer INSTANCE = new SetTimer();
    private SetTimer() {} // make constructor invisible to clients
    public static SetTimer getInstance() { return INSTANCE; }

    @Override
    public ClockState left(Context c) {
        // "inner first" semantics!
        // in the SetTimer state, the "left" button behaviour overrides
        // the default behaviour specified in the Timer superclass
        c.setMemTimer(0); // clicking on the button resets the memory to 0
        return this; // do not switch to a different state
    }
    @Override
    public String getLeftText() { return "reset"; }

    @Override
    public ClockState up(Context c) {
        c.setMemTimer(c.getMemTimer() + 5); // increase the memory with 5
        return this; // do not switch to a different state
    }
    @Override
    public String getUpText() { return "inc 5"; }

    @Override
    public ClockState right(Context c) {
        return transition(c, IdleTimer.getInstance());
    }
    @Override
    public String getRightText() { return "done"; }

    @Override
    protected ClockState doIt(Context c) {
        c.setMemTimer(c.getMemTimer() + 1); // increment memTimer on every tick
        return this;
    }

    @Override
    public String getDisplayString(Context c) {
        return "memTimer = " + c.getMemTimer();
    }

}
