package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * A small paper plane, the logo mark of the program. It is drawn with shapes so it looks the same
 * on every computer, whatever fonts are installed.
 */
class PlaneIcon implements Icon {

  private final int size;
  private final Color color;

  PlaneIcon(int size, Color color) {
    this.size = size;
    this.color = color;
  }

  @Override
  public void paintIcon(Component c, Graphics graphics, int x, int y) {
    final Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.translate(x, y);
    g2.scale(size, size);
    final Path2D.Double plane = new Path2D.Double();
    plane.moveTo(0.05, 0.45);
    plane.lineTo(0.95, 0.08);
    plane.lineTo(0.68, 0.92);
    plane.lineTo(0.46, 0.60);
    plane.closePath();
    g2.setColor(color);
    g2.fill(plane);
    g2.setColor(Theme.CARD);
    g2.setStroke(new java.awt.BasicStroke(0.06f));
    g2.draw(new java.awt.geom.Line2D.Double(0.46, 0.60, 0.95, 0.08));
    g2.dispose();
  }

  @Override
  public int getIconWidth() {
    return size;
  }

  @Override
  public int getIconHeight() {
    return size;
  }
}
