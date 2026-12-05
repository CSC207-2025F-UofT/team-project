package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;

/** A thin rounded progress bar: a pale track with a coloured part filled from the left. */
public class MeterBar extends JComponent {

  private static final int HEIGHT = 8;

  private double ratio;
  private Color color = Theme.MINT_DARK;

  /** Creates an empty bar. */
  public MeterBar() {
    setOpaque(false);
    setPreferredSize(new Dimension(1, HEIGHT));
    setMinimumSize(new Dimension(1, HEIGHT));
    setMaximumSize(new Dimension(Integer.MAX_VALUE, HEIGHT));
  }

  /**
   * Sets how much of the bar is filled.
   *
   * @param ratio the filled part, from 0 (empty) to 1 (full); values outside are clamped
   * @param color the colour of the filled part
   */
  public void setMeter(double ratio, Color color) {
    this.ratio = Math.max(0, Math.min(1, ratio));
    this.color = color;
    repaint();
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    final Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setColor(Theme.MIST);
    g2.fillRoundRect(0, 0, getWidth(), HEIGHT, HEIGHT, HEIGHT);
    final int filled = (int) Math.round(getWidth() * ratio);
    if (filled > 0) {
      g2.setColor(color);
      g2.fillRoundRect(0, 0, Math.max(filled, HEIGHT), HEIGHT, HEIGHT, HEIGHT);
    }
    g2.dispose();
  }
}
