package view;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxUI;

/**
 * A drop-down drawn as a white rounded field with a small arrow, to match the rounded text fields.
 */
public class RoundedComboBoxUI extends BasicComboBoxUI {

  private static final int ARC = 14;
  private static final int ARROW_WIDTH = 30;
  private static final int ARROW_SIZE = 8;

  /**
   * Called by Swing to create the UI of a combo box.
   *
   * @param component the combo box
   * @return the rounded UI
   */
  public static ComponentUI createUI(JComponent component) {
    return new RoundedComboBoxUI();
  }

  @Override
  public void installUI(JComponent component) {
    super.installUI(component);
    component.setOpaque(false);
    ((JComboBox<?>) component).setBorder(new RoundedBorder(Theme.MIST, ARC, 4));
  }

  @Override
  protected JButton createArrowButton() {
    final JButton button =
        new JButton() {
          @Override
          protected void paintComponent(Graphics graphics) {
            final Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Theme.SKY_DARK);
            final int cx = getWidth() / 2;
            final int cy = getHeight() / 2;
            g2.fillPolygon(
                new int[] {cx - ARROW_SIZE / 2, cx + ARROW_SIZE / 2, cx},
                new int[] {cy - ARROW_SIZE / 4, cy - ARROW_SIZE / 4, cy + ARROW_SIZE / 4 + 1},
                3);
            g2.dispose();
          }
        };
    button.setContentAreaFilled(false);
    button.setBorder(null);
    button.setFocusPainted(false);
    button.setOpaque(false);
    button.setPreferredSize(new Dimension(ARROW_WIDTH, 0));
    return button;
  }

  @Override
  public void update(Graphics graphics, JComponent component) {
    final Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(Theme.CARD);
    g2.fillRoundRect(0, 0, component.getWidth(), component.getHeight(), ARC, ARC);
    g2.dispose();
    paint(graphics, component);
  }

  @Override
  public void paintCurrentValueBackground(Graphics graphics, Rectangle bounds, boolean hasFocus) {
    // The rounded background is already painted by update.
  }
}
