package view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * A white surface with rounded corners and a thin outline, used for cards and forms. The
 * outline colour can change, for example to show hover.
 */
class RoundedPanel extends JPanel {
    private final int radius;
    private Color fill = Theme.SURFACE;
    private Color outline = Theme.BORDER;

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

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (outline != null) {
                g.setColor(outline);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
        } finally {
            g.dispose();
        }
        super.paintComponent(graphics);
    }
}
