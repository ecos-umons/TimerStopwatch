package gui;

import states.EventListener;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.io.Serial;
import java.util.List;

/**
 * @author tommens
 * This class extends the HeadlessGUI to draw a real GUI on the screen.
 * <p>
 * Only the visual aspects (layout, fonts, shapes) are defined here.
 * The interaction with the state machine is entirely inherited from HeadlessGUI:
 * the same three buttons (left, up and right button) trigger left(), up() and right() on the
 * EventListener, and the same three labels (display, mode and state label) show the
 * display text, the mode and the current state.
 */
public class SwingGUI extends HeadlessGUI {

    private static final Color BACKGROUND = new Color(0x1E222B);
    private static final Color SCREEN     = new Color(0x0F1412);
    private static final Color ACCENT     = new Color(0x4FC3F7);

    public SwingGUI(EventListener o) { super(o); }

    @Override
    protected void initGUI() {
        super.initGUI(); // creates the three buttons and the three labels

        var myFrame = new JFrame("Chronometer");
        var root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        // header: mode label on the left, state label on the right
        getModeLabel().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        getModeLabel().setForeground(ACCENT);
        getStateLabel().setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        getStateLabel().setForeground(ACCENT);
        var header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(getModeLabel(), BorderLayout.WEST);
        header.add(getStateLabel(), BorderLayout.EAST);

        // screen: the main display (display label) in a large font on a rounded panel
        getDisplayLabel().setHorizontalAlignment(SwingConstants.CENTER);
        getDisplayLabel().setFont(new Font(Font.MONOSPACED, Font.BOLD, 34));
        getDisplayLabel().setForeground(ACCENT);
        var screen = new RoundedPanel();
        screen.setLayout(new BorderLayout());
        screen.setBorder(BorderFactory.createEmptyBorder(28, 24, 28, 24));
        screen.setPreferredSize(new Dimension(460, 120));
        screen.add(getDisplayLabel(), BorderLayout.CENTER);

        var centre = new JPanel(new BorderLayout(0, 10));
        centre.setOpaque(false);
        centre.add(header, BorderLayout.NORTH);
        centre.add(screen, BorderLayout.CENTER);

        // the three buttons, next to each other
        var buttons = new JPanel(new GridLayout(1, 3, 12, 0));
        buttons.setOpaque(false);
        for (JButton b : List.of(getLeftButton(), getUpButton(), getRightButton())) {
            styleButton(b);
            buttons.add(b);
        }

        root.add(centre, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);

        myFrame.setContentPane(root);
        myFrame.pack();
        myFrame.setMinimumSize(myFrame.getSize());
        myFrame.setLocationRelativeTo(null); // centre on screen
        myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        myFrame.setVisible(true);
    }

    @Override
    protected void beep() {
        Toolkit.getDefaultToolkit().beep();
    }

    private void styleButton(JButton b) {
        b.setUI(new RoundedButtonUI());
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 48));
    }

    /** A dark panel with rounded corners and an outline, used as the display screen. */
    private static class RoundedPanel extends JPanel {
        @Serial
        private static final long serialVersionUID = 1L;

        RoundedPanel() { setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            var g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(SCREEN);
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 24, 24);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(ACCENT);
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 24, 24);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Flat rounded button look, slightly darker when hovered or pressed. */
    private static final class RoundedButtonUI extends BasicButtonUI {
        @Override
        public void paint(Graphics g, JComponent c) {
            if (!(c instanceof AbstractButton b)) {
                return; // only buttons are painted
            }
            var g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Color fill = ACCENT;
            if (b.getModel().isPressed()) {
                fill = ACCENT.darker().darker();
            } else if (b.getModel().isRollover()) {
                fill = ACCENT.darker();
            }

            int w = c.getWidth();
            int h = c.getHeight();
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 18, 18);

            // the button label, as set by the state machine via HeadlessGUI.updateUI
            g2.setFont(b.getFont());
            g2.setColor(BACKGROUND);
            FontMetrics fm = g2.getFontMetrics();
            var text = b.getText();
            g2.drawString(text, (w - fm.stringWidth(text)) / 2,
                          (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
