package view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;

/**
 * A white surface with rounded corners and a thin outline, used for cards and forms. The
 * outline colour can change, for example to show hover.
 */
class RoundedPanel extends JPanel {
    private final int radius;
    private Color fill = Theme.SURFACE;
    private Color outline = Theme.BORDER;
    private boolean roundsChildren;
    private Area cornerMask;
    private int maskWidth;
    private int maskHeight;

    RoundedPanel(LayoutManager layout, int radius) {
        super(layout);
        this.radius = radius;
        setOpaque(false);
    }

    void setOutline(Color outline) {
        this.outline = outline;
        repaint();
    }

    void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    /**
     * Rounds children that reach the panel's edges, such as a photo that fills a card's top,
     * by painting over their corners with the colour behind the panel. The outline is then
     * drawn on top of them. Needs a parent with a solid background.
     */
    void setRoundsChildren(boolean roundsChildren) {
        this.roundsChildren = roundsChildren;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setColor(fill);
            if (roundsChildren) {
                // The corners are trimmed after the children, so a plain rectangle will do; it
                // is much quicker to paint than a smoothed rounded one.
                g.fillRect(0, 0, getWidth(), getHeight());
            } else {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                if (outline != null) {
                    g.setColor(outline);
                    g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                }
            }
        } finally {
            g.dispose();
        }
        super.paintComponent(graphics);
    }

    @Override
    protected void paintChildren(Graphics graphics) {
        super.paintChildren(graphics);
        if (!roundsChildren) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Container parent = getParent();
            g.setColor(parent != null ? parent.getBackground() : Theme.BACKGROUND);
            g.fill(cornerMask());
            if (outline != null) {
                g.setColor(outline);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
        } finally {
            g.dispose();
        }
    }

    /**
     * The parts of the four corner squares outside the rounded shape. Only these small squares
     * are smoothed, not the whole panel, so trimming stays cheap while scrolling. Kept until
     * the panel's size changes.
     */
    private Area cornerMask() {
        int width = getWidth();
        int height = getHeight();
        if (cornerMask == null || maskWidth != width || maskHeight != height) {
            Area squares = new Area();
            int size = radius + 1;
            squares.add(new Area(new Rectangle(0, 0, size, size)));
            squares.add(new Area(new Rectangle(width - size, 0, size, size)));
            squares.add(new Area(new Rectangle(0, height - size, size, size)));
            squares.add(new Area(new Rectangle(width - size, height - size, size, size)));
            squares.subtract(new Area(new RoundRectangle2D.Double(
                    0, 0, width - 1, height - 1, radius, radius)));
            cornerMask = squares;
            maskWidth = width;
            maskHeight = height;
        }
        return cornerMask;
    }
}
