package states.stopwatch;

public abstract class ActiveStopwatch extends AbstractStopwatch {

    // This is a composite state, so its Instance() is its initial substate RunningStopwatch
    public static ActiveStopwatch Instance() {
        return RunningStopwatch.Instance();
    }

}
