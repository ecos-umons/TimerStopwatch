package states.timer;

import states.Context;

public class RingingTimer extends ActiveTimer {

    // use Singleton design pattern
    private RingingTimer() {} // make constructor invisible to clients
    private static RingingTimer instance = null;
    public static RingingTimer Instance() {
        if (instance == null) instance = new RingingTimer();
        return instance;
    }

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
