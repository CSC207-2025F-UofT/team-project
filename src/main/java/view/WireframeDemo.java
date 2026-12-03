package view;

import javax.swing.SwingUtilities;

/**
 * Temporary entry point for previewing the UI wireframe without any use-case or
 * data-access wiring. The real application starts through {@code app.Main}; this class
 * only makes the layout shell runnable for review and the demo.
 */
public final class WireframeDemo {
  private WireframeDemo() {}

  /**
   * Launches the wireframe window.
   *
   * @param args command-line arguments (unused)
   */
  public static void main(final String[] args) {
    SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
  }
}
