package view;

import javax.swing.*;
import java.awt.*;

/**
 * A short horizontal line of a given thickness which is shown next to each option in the Width dropdown.
 */
public class LineWidthIcon implements Icon {
    private static final int ICON_WIDTH = 40;
    private static final int ICON_HEIGHT = 22;

    private final int lineWidth;

    public LineWidthIcon(int lineWidth) {
        this.lineWidth = lineWidth;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        final int middle = y + ICON_HEIGHT / 2;
        g2.drawLine(x + 4 + lineWidth / 2, middle, x + ICON_WIDTH - 4 - lineWidth / 2, middle);
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return ICON_WIDTH;
    }

    @Override
    public int getIconHeight() {
        return ICON_HEIGHT;
    }
}
