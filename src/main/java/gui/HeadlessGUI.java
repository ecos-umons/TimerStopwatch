package gui;

import states.Context;
import states.EventListener;

import javax.swing.JButton;
import javax.swing.JLabel;

/**
 * @author tommens
 * This class represents a Headless GUI, which is a GUI that is never drawn on the screen,
 * even though it contains real buttons and labels. They are just not visible to the user.
 * Why is this useful? To be able to run automated tests on the GUI in headless mode
 * on remote servers that do not have a screen, without getting a Headless exception error.
 * In order to create a real Swing GUI, use the SwingGUI subclass of HeadlessGUI.
 */
public class HeadlessGUI {

    // the three buttons, which trigger the events left, up and right
    private JButton leftButton;
    private JButton upButton;
    private JButton rightButton;
    // the three labels, which show the display text, the mode and the current state
    private JLabel displayLabel;
    private JLabel modeLabel;
    private JLabel stateLabel;

    protected EventListener observer;

    public HeadlessGUI(EventListener o) {
        observer = o;
        initGUI();
        addEventListener(); }
    
    protected void initGUI() {
        //Notice that we initialise three buttons and three labels but we never display them.
        leftButton = new JButton();
        upButton = new JButton();
        rightButton = new JButton();
        displayLabel = new JLabel();
        modeLabel = new JLabel();
        stateLabel = new JLabel();
    }

    protected void addEventListener() {
    	// compact way of adding action listeners (since Java8, using lambda expressions)
    	leftButton.addActionListener(e -> observer.left());
        upButton.addActionListener(e -> observer.up());
        rightButton.addActionListener(e -> observer.right());
   }
    
    public void updateUI(Context c) {
        displayLabel.setText(c.getDisplayText());
        modeLabel.setText(c.getModeText());
        stateLabel.setText(c.getStateText());
        // update the button labels:
        leftButton.setText(c.getLeftText());
        upButton.setText(c.getUpText());
        rightButton.setText(c.getRightText());
        // while the timer is ringing, beep once on every update:
        if (c.isRinging()) {
            beep();
        }
    }

    // the buttons and labels, used by subclasses and by the tests
    public JButton getLeftButton() { return leftButton; }
    public JButton getUpButton() { return upButton; }
    public JButton getRightButton() { return rightButton; }
    public JLabel getDisplayLabel() { return displayLabel; }
    public JLabel getModeLabel() { return modeLabel; }
    public JLabel getStateLabel() { return stateLabel; }

    protected void beep() {
        // a headless GUI does not make any sound;
        // subclasses that produce a real sound should override this method
    }
       
}
