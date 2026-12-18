import gui.HeadlessGUI;
import gui.SwingGUI;
import states.Context;

import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class ChronometerMain {

    private final Context c;
    private final HeadlessGUI g;

    ChronometerMain(Context c, HeadlessGUI g) {
        this.c = c;
        this.g = g;
    }

    // One step of the application: update the user interface
    // and then ask the current state to do whatever it needs to do with tick().
    void step() {
        g.updateUI(c);
        c.tick();
    }

    // The method start() ensures that with a given period (in milliseconds)
    // step() is executed repeatedly. A javax.swing.Timer is used, so that each step
    // is executed on the Swing Event Dispatch Thread (EDT), i.e. the same thread that
    // handles the button clicks. As a result, the state machine is never accessed
    // by two threads at the same time.
    Timer start(int period) {
        g.updateUI(c); // show the initial state immediately
        Timer timer = new Timer(period, e -> step());
        timer.start();
        return timer;
    }

    public static void main(String[] args) {
        // Swing components must be created and used on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            Context c = new Context(); // create the state machine context
            SwingGUI g = new SwingGUI(c); // create the GUI and pass it the context
            new ChronometerMain(c, g).start(100); // and start running with a period of 100 millisecs
        });
    }

}
