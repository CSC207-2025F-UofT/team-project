package view;

import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/**
 * The background of the whole window: a soft pastel blue that fades into pastel mint from top to
 * bottom, like the sky of the landing page of a travel website. Everything is drawn on top of it.
 */
public class GradientPanel extends JPanel {

  /**
   * Creates the background.
   *
   * @param layout the layout of the panel
   */
  public GradientPanel(LayoutManager layout) {
    super(layout);
    setOpaque(true);
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    final Graphics2D g2 = (Graphics2D) graphics.create();
    g2.setPaint(new GradientPaint(0, 0, Theme.SKY, 0, getHeight(), Theme.SKY_FADE));
    g2.fillRect(0, 0, getWidth(), getHeight());
    g2.dispose();
  }
}
