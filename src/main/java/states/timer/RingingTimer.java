package states.timer;

import states.Context;

public final class RingingTimer extends ActiveTimer {

    // use Singleton design pattern
    private static final RingingTimer INSTANCE = new RingingTimer();
    private RingingTimer() {} // make constructor invisible to clients
    public static RingingTimer getInstance() { return INSTANCE; }

    @Override
    protected void entry(Context c) {
        super.entry(c);
        c.setRing(true);
    }

    @Override
    protected void exit(Context c) {
        super.exit(c);
        c.setRing(false);
    }

    @Override
    public String getDisplayString(Context c) {
        return "Time's up !";
    }

}
