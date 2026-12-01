package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Paints every button as a soft pill: its background colour with fully rounded ends, a little
 * darker when pressed and a little lighter when the mouse is over it.
 */
public class PillButtonUI extends BasicButtonUI {

  private static final float DARKEN = 0.92f;
  private static final float LIGHTEN = 0.35f;
  private static final int PAD_VERTICAL = 6;
  private static final int PAD_HORIZONTAL = 16;

  /**
   * Called by Swing to create the UI of a button.
   *
   * @param component the button
   * @return the pill UI
   */
  public static ComponentUI createUI(JComponent component) {
    return new PillButtonUI();
  }

  @Override
  public void installUI(JComponent component) {
    super.installUI(component);
    final AbstractButton button = (AbstractButton) component;
    button.setOpaque(false);
    button.setRolloverEnabled(true);
    button.setBorder(
        BorderFactory.createEmptyBorder(
            PAD_VERTICAL, PAD_HORIZONTAL, PAD_VERTICAL, PAD_HORIZONTAL));
    button.setFocusPainted(false);
    button.setMargin(new Insets(0, 0, 0, 0));
  }

  @Override
  public void update(Graphics graphics, JComponent component) {
    final AbstractButton button = (AbstractButton) component;
    final ButtonModel model = button.getModel();
    Color fill = button.getBackground();
    if (!button.isEnabled()) {
      fill = Theme.MIST;
    } else if (model.isPressed()) {
      fill = scale(fill, DARKEN);
    } else if (model.isRollover()) {
      fill = blendWithWhite(fill, LIGHTEN);
    }
    final Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(fill);
    g2.fillRoundRect(0, 0, component.getWidth(), component.getHeight(),
        component.getHeight(), component.getHeight());
    g2.dispose();
    paint(graphics, component);
  }

  private static Color scale(Color color, float factor) {
    return new Color(
        Math.round(color.getRed() * factor),
        Math.round(color.getGreen() * factor),
        Math.round(color.getBlue() * factor));
  }

  private static Color blendWithWhite(Color color, float amount) {
    return new Color(
        Math.round(color.getRed() + (255 - color.getRed()) * amount),
        Math.round(color.getGreen() + (255 - color.getGreen()) * amount),
        Math.round(color.getBlue() + (255 - color.getBlue()) * amount));
  }
}
