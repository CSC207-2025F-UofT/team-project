package view;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Holds the screen being shown. The landing-style screens (log in, sign up, home) are drawn
 * straight on the window background. Every other screen is put on a big white rounded card that
 * floats on the background with some space around it, so no screen ever has square corners
 * against the gradient.
 */
public class Surface extends JPanel {

  private static final int ARC = 32;
  private static final int FRAME_PADDING = 18;
  private static final int MARGIN = 20;
  private static final int TOP_MARGIN = 4;

  private boolean framed;

  /**
   * Creates the surface around the screens.
   *
   * @param content the component that shows the current screen
   */
  public Surface(JComponent content) {
    super(new BorderLayout());
    setOpaque(false);
    add(content, BorderLayout.CENTER);
    setFramed(false);
  }

  /**
   * Chooses whether the screen is drawn on a rounded card or directly on the background.
   *
   * @param framed true to draw the card
   */
  public void setFramed(boolean framed) {
    this.framed = framed;
    final int side = framed ? FRAME_PADDING + MARGIN : 0;
    final int top = framed ? FRAME_PADDING + TOP_MARGIN : 0;
    setBorder(BorderFactory.createEmptyBorder(top, side, side, side));
    revalidate();
    repaint();
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    if (framed) {
      final Graphics2D g2 = (Graphics2D) graphics.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setColor(Theme.BACKGROUND);
      final int width = getWidth() - 2 * MARGIN - 1;
      final int height = getHeight() - TOP_MARGIN - MARGIN - 1;
      g2.fillRoundRect(MARGIN, TOP_MARGIN, width, height, ARC, ARC);
      g2.setColor(Theme.CARD);
      g2.drawRoundRect(MARGIN, TOP_MARGIN, width, height, ARC, ARC);
      g2.dispose();
    }
  }
}
