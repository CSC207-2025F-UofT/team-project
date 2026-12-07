package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/**
 * One of the three stat bars (Energy, Sanity, Academic Survival): a
 * rounded track that fills up with the stat's colour, with the number
 * next to it. The bar turns red when the stat is about to run out,
 * because a stat at 0 loses the game.
 */
public class StatBar extends JComponent {

    /** The range of a stat (Player keeps every stat between these). */
    private static final int MAX_VALUE = 100;
    /** At this value or lower the bar is red. */
    private static final int LOW_VALUE = 20;

    private static final int BAR_HEIGHT = 10;
    /** Room kept on the right for the number. */
    private static final int NUMBER_WIDTH = 34;

    private final Color color;
    private int value = 0;

    public StatBar(Color color) {
        this.color = color;
        setFont(Theme.BOLD_FONT);
    }

    public void setValue(int value) {
        this.value = value;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(120, 20);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int trackWidth = getWidth() - NUMBER_WIDTH;
        int top = (getHeight() - BAR_HEIGHT) / 2;

        g2.setColor(Theme.DISABLED);
        g2.fillRoundRect(0, top, trackWidth, BAR_HEIGHT, BAR_HEIGHT, BAR_HEIGHT);

        int filled = trackWidth * Math.max(0, Math.min(MAX_VALUE, value)) / MAX_VALUE;
        if (filled > 0) {
            g2.setColor(value <= LOW_VALUE ? Theme.BAD : color);
            // Never narrower than the bar is tall, or the round ends look squashed.
            g2.fillRoundRect(0, top, Math.max(filled, BAR_HEIGHT), BAR_HEIGHT, BAR_HEIGHT, BAR_HEIGHT);
        }

        String number = Integer.toString(value);
        FontMetrics metrics = g2.getFontMetrics(getFont());
        g2.setFont(getFont());
        g2.setColor(value <= LOW_VALUE ? Theme.BAD : Theme.INK);
        g2.drawString(number, getWidth() - metrics.stringWidth(number),
                (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
        g2.dispose();
    }
}
