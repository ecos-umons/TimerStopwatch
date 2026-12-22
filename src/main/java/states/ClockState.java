package states;

import java.util.logging.Logger;

/* Abstract superclass of all states of the statechart.
 * The states do not store any data: the variables of the statechart are stored in the Context,
 * which is passed as a parameter to each event, action and transition.
 * As a result, each state can be a singleton that is shared by all contexts.
 */
public abstract class ClockState {

    private static final Logger LOGGER = Logger.getLogger(ClockState.class.getName());

    // label of a button that has no effect in the current state
    public static final String UNUSED = "(unused)";

    public abstract ClockState left(Context c); // button 1 pressed
    public String getLeftText() { return "change mode"; } // text to display on button 1

    public ClockState up(Context c) { return this; } // button 2 pressed (by default do nothing)
    public String getUpText() { return UNUSED; } // text to display on button 2

    public ClockState right(Context c) { return this; } // button 3 pressed (by default do nothing)
    public String getRightText() { return UNUSED; } // text to display on button 3

    public abstract String getDisplayString(Context c); // string to be displayed in GUI
    public abstract Mode getMode();

    // transition can only be used, but not overridden, by substates
    protected final ClockState transition(Context c, ClockState nextState) {
        exit(c); // execute the exit action of the current state
        nextState.entry(c); // execute the entry action of the target state
        return nextState; // and return the target state
    }

    // entry and exit and do actions can be redefined by, and are only visible to, substates
    protected void entry(Context c) {
        // the entry action of the state, which by default only logs the state being entered
        LOGGER.info(() -> "entering " + this.getClass().getName());
    }

    protected void exit(Context c) {
        // the exit action of the state, which by default only logs the state being exited
        LOGGER.info(() -> "exiting " + this.getClass().getName());
    }

    protected ClockState doIt(Context c) {
        // specific behaviour to be implemented in each state.
        // Will be called on each tick()
        return this;
    }

}
