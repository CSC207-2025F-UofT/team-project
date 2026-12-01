package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/** A panel drawn as a rounded card: a filled rounded rectangle with a coloured outline. */
public class RoundedPanel extends JPanel {

  private final int arc;
  private final Color fill;
  private final Color outline;
  private final int outlineWidth;

  /**
   * Creates the card.
   *
   * @param layout how the card lays out its content
   * @param arc the diameter of the rounded corners
   * @param fill the colour of the card
   * @param outline the colour of the outline
   * @param outlineWidth the thickness of the outline in pixels
   */
  public RoundedPanel(LayoutManager layout, int arc, Color fill, Color outline, int outlineWidth) {
    super(layout);
    this.arc = arc;
    this.fill = fill;
    this.outline = outline;
    this.outlineWidth = outlineWidth;
    setOpaque(false);
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    final Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(fill);
    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
    g2.setColor(outline);
    g2.setStroke(new BasicStroke(outlineWidth));
    final int half = outlineWidth / 2;
    g2.drawRoundRect(half, half, getWidth() - outlineWidth, getHeight() - outlineWidth, arc, arc);
    g2.dispose();
  }
}
