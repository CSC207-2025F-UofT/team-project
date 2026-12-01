package view;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * One entry of the top navigation bar. A normal entry is plain text that gets a white pill behind
 * it when it is the screen being shown or when the mouse is over it. An outlined entry (such as
 * Log Out) always has a thin white pill outline, like the "Start Planning" button of a website.
 */
class NavLink extends JButton {

  private static final int HEIGHT = 36;
  private static final int SIDE = 11;
  private static final int WHITE_ALPHA = 150;
  private static final int HOVER_ALPHA = 90;

  private final boolean outlined;
  private boolean selected;

  NavLink(String text, boolean outlined) {
    super(text);
    this.outlined = outlined;
    setUI(new BasicButtonUI());
    setContentAreaFilled(false);
    setOpaque(false);
    setFocusPainted(false);
    setRolloverEnabled(true);
    setBorder(BorderFactory.createEmptyBorder(0, SIDE, 0, SIDE));
    setForeground(Theme.INK);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    setFont(getFont().deriveFont(Font.PLAIN, 14f));
  }

  @Override
  public Dimension getPreferredSize() {
    return new Dimension(super.getPreferredSize().width, HEIGHT);
  }

  @Override
  public Dimension getMaximumSize() {
    return getPreferredSize();
  }

  @Override
  public void setSelected(boolean selected) {
    this.selected = selected;
    setFont(getFont().deriveFont(selected ? Font.BOLD : Font.PLAIN));
    repaint();
  }

  @Override
  public boolean isSelected() {
    return selected;
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    final Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    final int arc = getHeight();
    if (selected) {
      g2.setColor(new java.awt.Color(255, 255, 255, 255));
      g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
    } else if (getModel().isRollover()) {
      g2.setColor(new java.awt.Color(255, 255, 255, WHITE_ALPHA));
      g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
    }
    if (outlined) {
      g2.setColor(new java.awt.Color(255, 255, 255, getModel().isRollover() ? WHITE_ALPHA : 255));
      g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
      g2.setColor(new java.awt.Color(Theme.SKY_DARK.getRed(), Theme.SKY_DARK.getGreen(),
          Theme.SKY_DARK.getBlue(), HOVER_ALPHA));
      g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
    }
    g2.dispose();
    super.paintComponent(graphics);
  }
}
