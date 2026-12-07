package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.event.MouseWheelEvent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;

/** Layout helpers shared by the resume builder's form and its entry cards. */
final class ResumeFormLayout {

  private ResumeFormLayout() {
  }

  /** Adds a cell to a two-column grid, stretching it across the row's width. */
  static void addCell(JPanel grid, Component cell, int column, int row, int width) {
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = column;
    constraints.gridy = row;
    constraints.gridwidth = width;
    constraints.weightx = 1;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.anchor = GridBagConstraints.NORTHWEST;
    constraints.insets = new Insets(0, column == 0 ? 0 : 6, 8, column == 0 && width == 1 ? 6 : 0);
    grid.add(cell, constraints);
  }

  /** Puts a caption above a text field (wrapping text areas in a scroll pane) and names it. */
  static JPanel labeled(String caption, JTextComponent field, String name) {
    field.setName(name);
    Component input = field;
    if (field instanceof JTextArea) {
      JTextArea area = (JTextArea) field;
      area.setLineWrap(true);
      area.setWrapStyleWord(true);
      input = nestedScrollPane(area);
    }
    JPanel panel = new JPanel(new BorderLayout(0, 3));
    if (!caption.isEmpty()) {
      JLabel label = new JLabel(caption);
      label.setLabelFor(field);
      panel.add(label, BorderLayout.NORTH);
    }
    field.getAccessibleContext().setAccessibleName(name);
    panel.add(input, BorderLayout.CENTER);
    return panel;
  }

  /**
   * Wraps a text area in a scroll pane that lives inside the form's own scroll pane. Swing gives
   * mouse-wheel and trackpad scrolling to the innermost scroll pane under the pointer, even when it
   * has nothing to scroll, so without this the form stops scrolling whenever the pointer is over
   * a multi-line box. Here the box scrolls its own text while it can, then passes the scrolling
   * on to the form, as web pages do.
   */
  static JScrollPane nestedScrollPane(Component view) {
    JScrollPane inner = new JScrollPane(view);
    inner.setWheelScrollingEnabled(false);
    inner.addMouseWheelListener(event -> scrollOrPassOn(inner, event));
    return inner;
  }

  /** Scrolls the inner pane if it can move that way, otherwise hands the event to its parent. */
  static void scrollOrPassOn(JScrollPane inner, MouseWheelEvent event) {
    double rotation = event.getPreciseWheelRotation();
    if (rotation == 0) {
      return;
    }
    JScrollBar bar = inner.getVerticalScrollBar();
    int direction = rotation < 0 ? -1 : 1;
    boolean canMove = bar.isVisible() && (direction < 0
        ? bar.getValue() > bar.getMinimum()
        : bar.getValue() + bar.getVisibleAmount() < bar.getMaximum());
    if (canMove) {
      int step = (int) Math.round(rotation * event.getScrollAmount()
          * bar.getUnitIncrement(direction));
      bar.setValue(bar.getValue() + (step == 0 ? direction : step));
      return;
    }
    JScrollPane outer =
        (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, inner);
    if (outer != null) {
      outer.dispatchEvent(SwingUtilities.convertMouseEvent(inner, event, outer));
    }
  }
}
