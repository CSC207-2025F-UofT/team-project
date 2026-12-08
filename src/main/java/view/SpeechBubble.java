package view;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * A rounded white box with a little tail on its left edge, pointing at
 * whoever is speaking. Put the words inside it like in any panel.
 *
 * The tail can be switched off, which turns it into a plain box for
 * text that nobody is saying (what happened after a conversation).
 */
public class SpeechBubble extends JPanel {

    /** How far the tail sticks out to the left. */
    private static final int TAIL = 12;
    private static final int CORNER = 18;
    /** How far down the left edge the tail sits. */
    private static final int TAIL_TOP = 22;

    private boolean tailShown = true;

    public SpeechBubble() {
        setLayout(new BorderLayout());
        setOpaque(false);
        // Room for the tail on the left, and some air around the words.
        setBorder(BorderFactory.createEmptyBorder(12, TAIL + 14, 12, 14));
    }

    /** Shows or hides the tail. Without it, nobody in particular is speaking. */
    public void setTailShown(boolean tailShown) {
        this.tailShown = tailShown;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth() - TAIL - 1;
        int height = getHeight() - 1;

        g2.setColor(Theme.CARD);
        g2.fillRoundRect(TAIL, 0, width, height, CORNER, CORNER);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(TAIL, 0, width, height, CORNER, CORNER);

        if (tailShown) {
            int[] xs = {TAIL + 1, 0, TAIL + 1};
            int[] ys = {TAIL_TOP, TAIL_TOP + 8, TAIL_TOP + 16};
            g2.setColor(Theme.CARD);
            g2.fillPolygon(xs, ys, 3);
            // Only the two outer edges get a line, so the tail joins the box.
            g2.setColor(Theme.BORDER);
            g2.drawLine(xs[0], ys[0], xs[1], ys[1]);
            g2.drawLine(xs[1], ys[1], xs[2], ys[2]);
        }
        g2.dispose();
    }
}
