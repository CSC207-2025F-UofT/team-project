package view.spellcheck;

import interface_adapter.spellcheck.SpellcheckController;
import interface_adapter.spellcheck.SpellcheckState;
import interface_adapter.spellcheck.SpellcheckViewModel;
import interface_adapter.spellcheck.SpellcheckViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Swing UI panel for the spellcheck feature. Runs spellcheck on a text area and allows accepting or ignoring
 * suggestions.
 *
 */
public class SpellcheckView extends JPanel implements SpellcheckViewModelListener {
    private final SpellcheckController spellcheckController;
    private final SpellcheckViewModel spellcheckViewModel;
    private final JTextArea editorTextArea;
    private final JPanel suggestionsPanel;

    /**
     * Constructs a SpellcheckView attached to a target JTextArea.
     *
     * @param spellcheckController the controller that triggers spellcheck execution
     * @param spellcheckViewModel  the view model holding spellcheck state and suggestions
     * @param editorTextArea       the document text area to check and apply suggestions to
     */
    public SpellcheckView(SpellcheckController spellcheckController,
                          SpellcheckViewModel spellcheckViewModel,
                          JTextArea editorTextArea) {
        this.spellcheckController = spellcheckController;
        this.spellcheckViewModel = spellcheckViewModel;
        this.editorTextArea = editorTextArea;
        this.spellcheckViewModel.addListener(this);

        this.setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton checkButton = new JButton("Spellcheck");
        checkButton.addActionListener(event ->
                this.spellcheckController.execute(this.editorTextArea.getText()));
        topBar.add(checkButton);

        this.suggestionsPanel = new JPanel();
        this.suggestionsPanel.setLayout(new BoxLayout(this.suggestionsPanel, BoxLayout.Y_AXIS));

        this.add(topBar, BorderLayout.NORTH);
        this.add(new JScrollPane(this.suggestionsPanel), BorderLayout.CENTER);
    }

    @Override
    public void stateChanged() {
        SpellcheckState state = this.spellcheckViewModel.getState();

        if (state.getErrorMessage() != null) {
            JOptionPane.showMessageDialog(this, state.getErrorMessage(),
                    "Spellcheck Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        renderSuggestions((List<String>) state.getSuggestions());
    }

    private void renderSuggestions(List<String> suggestions) {
        this.suggestionsPanel.removeAll();

        if (suggestions.isEmpty()) {
            this.suggestionsPanel.add(new JLabel("No spelling errors found."));
        }
        else {
            for (String suggestion : suggestions) {
                this.suggestionsPanel.add(createSuggestionRow(suggestion));
            }
        }
        this.suggestionsPanel.revalidate();
        this.suggestionsPanel.repaint();

    }

    private JPanel createSuggestionRow(String suggestion) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel(suggestion));

        String[] parts = suggestion.split(" -> ");
        if (parts.length == 2) {
            String wrongWord = parts[0];
            String replacement = parts[1].split(", ")[0];

            JButton acceptButton = new JButton("Accept");
            acceptButton.addActionListener(event -> {
                String updated = this.editorTextArea.getText().replaceFirst(
                        "\\b" + Pattern.quote(wrongWord) + "\\b",
                        java.util.regex.Matcher.quoteReplacement(replacement));
                this.editorTextArea.setText(updated);
                removeRow(row);
            });
            row.add(acceptButton);
        }

        JButton ignoreButton = new JButton("Ignore");
        ignoreButton.addActionListener(event -> removeRow(row));
        row.add(ignoreButton);

        return row;
    }

    private void removeRow(JPanel row) {
        this.suggestionsPanel.remove(row);
        if (this.suggestionsPanel.getComponentCount() == 0) {
            this.suggestionsPanel.add(new JLabel("All errors resolved."));
        }
        this.suggestionsPanel.revalidate();
        this.suggestionsPanel.repaint();
    }
}
