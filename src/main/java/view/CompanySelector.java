package view;

import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Looks up public boards by employer name in the local directory. */
final class CompanySelector extends JPanel {
  private final JTextField name = new JTextField(17);
  private final JComboBox<String> choices = new JComboBox<>();
  private final JButton jooble = new JButton("Search on Jooble");
  private final List<Map.Entry<String, String>> directory;
  private final List<Map.Entry<String, String>> matches = new ArrayList<>();
  private String chosenToken;
  private boolean updating;
  private boolean fallbackAvailable;

  CompanySelector(Map<String, String> companies, Runnable changed, Runnable search) {
    super(new FlowLayout(FlowLayout.LEADING, 8, 0));
    directory = new ArrayList<>(companies.entrySet());
    directory.sort(
        Map.Entry.<String, String>comparingByValue(String.CASE_INSENSITIVE_ORDER)
            .thenComparing(Map.Entry.comparingByKey()));
    JLabel label = new JLabel("Company (optional)");
    label.setLabelFor(name);
    add(label);
    add(name);
    choices.getAccessibleContext().setAccessibleName("Matching companies");
    add(choices);
    add(jooble);
    name.addActionListener(event -> search.run());
    name.getDocument()
        .addDocumentListener(
            new DocumentListener() {
              @Override
              public void insertUpdate(DocumentEvent event) {
                refresh(changed);
              }

              @Override
              public void removeUpdate(DocumentEvent event) {
                refresh(changed);
              }

              @Override
              public void changedUpdate(DocumentEvent event) {
                refresh(changed);
              }
            });
    choices.addActionListener(
        event -> {
          int index = choices.getSelectedIndex() - 1;
          if (!updating && index >= 0) {
            Map.Entry<String, String> match = matches.get(index);
            name.setText(match.getValue());
            chosenToken = match.getKey();
            changed.run();
          }
        });
    refresh(() -> {});
  }

  private void refresh(Runnable changed) {
    chosenToken = null;
    String text = companyName().toLowerCase(Locale.ROOT);
    matches.clear();
    DefaultComboBoxModel<String> options = new DefaultComboBoxModel<>();
    for (Map.Entry<String, String> entry : directory) {
      if (entry.getValue().toLowerCase(Locale.ROOT).contains(text)) {
        matches.add(entry);
      }
    }
    String prompt = text.isEmpty() ? "All companies" : "Browse matches";
    options.addElement(
        matches.isEmpty() ? "No directory matches" : prompt + " (" + matches.size() + ")");
    for (Map.Entry<String, String> entry : matches) {
      options.addElement(entry.getValue());
    }
    updating = true;
    choices.setModel(options);
    if (matches.size() == 1) {
      choices.setSelectedIndex(1);
    }
    updating = false;
    choices.setEnabled(name.isEnabled() && !matches.isEmpty());
    jooble.setVisible(fallbackAvailable && matches.isEmpty());
    changed.run();
  }

  String companyName() {
    return name.getText().strip();
  }

  String selectedBoard() {
    if (chosenToken != null || companyName().isEmpty()) {
      return chosenToken;
    }
    if (matches.size() == 1) {
      return matches.get(0).getKey();
    }
    List<Map.Entry<String, String>> exact = new ArrayList<>();
    for (Map.Entry<String, String> match : matches) {
      if (match.getValue().equalsIgnoreCase(companyName())) {
        exact.add(match);
      }
    }
    return exact.size() == 1 ? exact.get(0).getKey() : null;
  }

  boolean hasMatches() {
    return !matches.isEmpty();
  }

  void enableJooble(String buttonLabel, Runnable action) {
    fallbackAvailable = true;
    jooble.setText(buttonLabel);
    jooble.addActionListener(event -> action.run());
    jooble.setVisible(matches.isEmpty());
  }

  void setSearchEnabled(boolean enabled) {
    name.setEnabled(enabled);
    choices.setEnabled(enabled && hasMatches());
    jooble.setEnabled(enabled);
  }
}
