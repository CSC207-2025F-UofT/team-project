package view;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/**
 * A slim scroll bar like the ones on modern websites: no arrow buttons, no track, and a rounded
 * pastel thumb.
 */
public class SlimScrollBarUI extends BasicScrollBarUI {

  private static final int WIDTH = 10;
  private static final int INSET = 2;

  /**
   * Called by Swing to create the UI of a scroll bar.
   *
   * @param component the scroll bar
   * @return the slim UI
   */
  public static ComponentUI createUI(JComponent component) {
    return new SlimScrollBarUI();
  }

  @Override
  protected JButton createDecreaseButton(int orientation) {
    return emptyButton();
  }

  @Override
  protected JButton createIncreaseButton(int orientation) {
    return emptyButton();
  }

  private static JButton emptyButton() {
    final JButton button = new JButton();
    button.setPreferredSize(new Dimension(0, 0));
    button.setMinimumSize(new Dimension(0, 0));
    button.setMaximumSize(new Dimension(0, 0));
    return button;
  }

  @Override
  public Dimension getPreferredSize(JComponent component) {
    return new Dimension(WIDTH + 2 * INSET, WIDTH + 2 * INSET);
  }

  @Override
  protected void paintTrack(Graphics graphics, JComponent component, Rectangle bounds) {
    // No track: the thumb floats on the page.
  }

  @Override
  protected void paintThumb(Graphics graphics, JComponent component, Rectangle bounds) {
    if (bounds.isEmpty() || !scrollbar.isEnabled()) {
      return;
    }
    final Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(isThumbRollover() ? Theme.SKY_DARK : Theme.SKY);
    final int arc = WIDTH;
    g2.fillRoundRect(
        bounds.x + INSET, bounds.y + INSET, bounds.width - 2 * INSET, bounds.height - 2 * INSET,
        arc, arc);
    g2.dispose();
  }
}
