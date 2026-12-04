package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/**
 * A growable list of numbered entry cards (for example jobs) with an add button underneath.
 * Each card lays out its fields two per row and has its own Remove button.
 */
final class ResumeEntryList extends JPanel {

  static final String REMOVE_LABEL = "Remove";

  private final String noun;
  private final String[] labels;
  private final DocumentListener fieldListener;
  private final Runnable onChange;
  private final JPanel cards = new JPanel(new GridBagLayout());
  private final List<Card> entries = new ArrayList<>();

  /**
   * Creates an empty list.
   *
   * @param noun what one entry is called, used to number the cards ("Experience 1")
   * @param labels one label per field; a label containing "one per line" gets a text area
   * @param addLabel the add button's text
   * @param fieldListener told about every keystroke in any card
   * @param onChange run after a card is added or removed
   */
  ResumeEntryList(String noun, String[] labels, String addLabel, DocumentListener fieldListener,
      Runnable onChange) {
    super(new BorderLayout(0, 8));
    this.noun = noun;
    this.labels = labels.clone();
    this.fieldListener = fieldListener;
    this.onChange = onChange;
    JButton addButton = new JButton(addLabel);
    addButton.setName(addLabel);
    addButton.addActionListener(event -> {
      Card card = addEntry(new String[0]);
      card.fields.get(0).requestFocusInWindow();
      onChange.run();
    });
    JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
    addRow.add(addButton);
    add(cards, BorderLayout.CENTER);
    add(addRow, BorderLayout.SOUTH);
  }

  int count() {
    return entries.size();
  }

  Card addEntry(String[] values) {
    Card card = new Card(values);
    entries.add(card);
    layoutCards();
    return card;
  }

  void clear() {
    entries.clear();
    layoutCards();
  }

  <T> List<T> read(Function<String[], T> factory) {
    List<T> items = new ArrayList<>();
    for (Card card : entries) {
      items.add(factory.apply(card.values()));
    }
    return items;
  }

  private void removeEntry(Card card) {
    entries.remove(card);
    layoutCards();
    onChange.run();
  }

  private void layoutCards() {
    cards.removeAll();
    for (int index = 0; index < entries.size(); index++) {
      Card card = entries.get(index);
      card.setNumber(noun + " " + (index + 1));
      GridBagConstraints constraints = new GridBagConstraints();
      constraints.gridx = 0;
      constraints.gridy = index;
      constraints.weightx = 1;
      constraints.fill = GridBagConstraints.HORIZONTAL;
      constraints.insets = new Insets(0, 0, 8, 0);
      cards.add(card, constraints);
    }
    cards.revalidate();
    cards.repaint();
  }

  private static String hintFor(String label) {
    if ("End date".equals(label)) {
      return "End date (leave blank if current)";
    }
    if ("Start date".equals(label)) {
      return "Start date (e.g. Sep 2024)";
    }
    if ("Expiry date".equals(label)) {
      return "Expiry date (optional)";
    }
    return label;
  }

  /** One entry: a numbered card with its fields and a Remove button. */
  private final class Card extends JPanel {
    private final JLabel number = new JLabel();
    private final List<JTextComponent> fields = new ArrayList<>();

    Card(String[] values) {
      super(new BorderLayout(0, 6));
      setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(new Color(215, 215, 215)),
          BorderFactory.createEmptyBorder(8, 10, 10, 10)));

      number.setFont(number.getFont().deriveFont(Font.BOLD));
      JButton removeButton = new JButton(REMOVE_LABEL);
      removeButton.addActionListener(event -> removeEntry(this));
      JPanel top = new JPanel(new BorderLayout());
      top.add(number, BorderLayout.WEST);
      top.add(removeButton, BorderLayout.EAST);

      JPanel grid = new JPanel(new GridBagLayout());
      for (int index = 0; index < labels.length; index++) {
        boolean multiLine = labels[index].contains("one per line");
        JTextComponent field = multiLine ? new JTextArea(4, 20) : new JTextField(12);
        field.setText(index < values.length && values[index] != null ? values[index] : "");
        field.getDocument().addDocumentListener(fieldListener);
        fields.add(field);
        JPanel cell = ResumeFormLayout.labeled(hintFor(labels[index]), field, labels[index]);
        ResumeFormLayout.addCell(grid, cell, multiLine ? 0 : index % 2, index / 2,
            multiLine ? 2 : 1);
      }
      add(top, BorderLayout.NORTH);
      add(grid, BorderLayout.CENTER);
    }

    void setNumber(String text) {
      number.setText(text);
      setName(text);
    }

    String[] values() {
      String[] values = new String[fields.size()];
      for (int index = 0; index < values.length; index++) {
        values[index] = fields.get(index).getText();
      }
      return values;
    }
  }
}
