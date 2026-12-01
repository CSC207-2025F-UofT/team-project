package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;

/**
 * An eyedropper drawn with shapes, for the eyedropper icon.
 */
public class EyedropperIcon implements Icon {
    private static final int SIZE = 18;

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.transform(AffineTransform.getRotateInstance(Math.toRadians(45), SIZE / 2.0, SIZE / 2.0));
        final Color ink = c != null && !c.isEnabled() ? Color.GRAY : new Color(40, 40, 40);

        g2.setColor(ink);
        g2.fill(new RoundRectangle2D.Double(6.5, -1, 5, 6, 4, 4));
        g2.fill(new RoundRectangle2D.Double(4.5, 5, 9, 2.5, 2, 2));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(new RoundRectangle2D.Double(7, 7.5, 4, 8, 2, 2));
        g2.draw(new java.awt.geom.Line2D.Double(9, 15.5, 9, 19));
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return SIZE;
    }

    @Override
    public int getIconHeight() {
        return SIZE;
    }
}
