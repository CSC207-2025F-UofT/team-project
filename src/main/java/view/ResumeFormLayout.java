package view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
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
      input = new JScrollPane(area);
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
}
