package view;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;

/**
 * Lays out a single component so that it is at most a given width and centred horizontally. On a
 * wide or full-screen window the content stays a comfortable reading width in the middle of the
 * page instead of sticking to the left, like the content column of a website.
 */
public class CenteredLayout implements LayoutManager {

  private final int maxWidth;

  /**
   * Creates the layout.
   *
   * @param maxWidth the widest the content may be, in pixels
   */
  public CenteredLayout(int maxWidth) {
    this.maxWidth = maxWidth;
  }

  @Override
  public void addLayoutComponent(String name, Component comp) {
    // The layout keeps no per-component data.
  }

  @Override
  public void removeLayoutComponent(Component comp) {
    // The layout keeps no per-component data.
  }

  @Override
  public Dimension preferredLayoutSize(Container parent) {
    return sizeOf(parent, true);
  }

  @Override
  public Dimension minimumLayoutSize(Container parent) {
    return sizeOf(parent, false);
  }

  private Dimension sizeOf(Container parent, boolean preferred) {
    final Insets insets = parent.getInsets();
    int width = 0;
    int height = 0;
    if (parent.getComponentCount() > 0) {
      final Component child = parent.getComponent(0);
      final Dimension size = preferred ? child.getPreferredSize() : child.getMinimumSize();
      width = Math.min(size.width, maxWidth);
      height = size.height;
    }
    return new Dimension(width + insets.left + insets.right, height + insets.top + insets.bottom);
  }

  @Override
  public void layoutContainer(Container parent) {
    if (parent.getComponentCount() == 0) {
      return;
    }
    final Insets insets = parent.getInsets();
    final int available = parent.getWidth() - insets.left - insets.right;
    final int width = Math.min(available, maxWidth);
    final int x = insets.left + (available - width) / 2;
    parent.getComponent(0)
        .setBounds(x, insets.top, width, parent.getHeight() - insets.top - insets.bottom);
  }
}
