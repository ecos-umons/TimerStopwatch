package states.stopwatch;

public abstract class ActiveStopwatch extends AbstractStopwatch {

    // This is a composite state, so its getInstance() is its initial substate RunningStopwatch
    public static ActiveStopwatch getInstance() {
        return RunningStopwatch.getInstance();
    }

}
