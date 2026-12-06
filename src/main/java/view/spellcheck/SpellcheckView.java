package view.spellcheck;

import interface_adapter.spellcheck.SpellcheckState;
import interface_adapter.spellcheck.SpellcheckViewModel;
import interface_adapter.spellcheck.SpellcheckViewModelListener;

import javax.swing.*;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;
import javax.swing.text.StyledDocument;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * View for the spellcheck use case. Sidebar panel that displays spellcheck suggestions and provides accept / ignore
 * suggestions. Acceptance preserves style.
 */
public class SpellcheckView extends JPanel implements SpellcheckViewModelListener {
    private final SpellcheckViewModel spellcheckViewModel;
    private final JTextComponent editorTextComponent;
    private final JPanel suggestionsContainer;

    /**
     * Constructs a SpellcheckView object corresponding to a corresponding text component.
     * @param spellcheckViewModel the view model holding spellcheck state and suggestions
     * @param editorTextComponent the document text component to apply suggestions to
     */
    public SpellcheckView(SpellcheckViewModel spellcheckViewModel,
                          JTextComponent editorTextComponent) {
        this.spellcheckViewModel = spellcheckViewModel;
        this.editorTextComponent = editorTextComponent;
        this.spellcheckViewModel.addListener(this);

        this.setLayout(new BorderLayout());
        this.setPreferredSize(new Dimension(250, 0));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        headerPanel.add(new JLabel("Spellcheck Suggestions"));

        JButton closeButton = new JButton("X");
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false);
            }
        });
        headerPanel.add(closeButton);

        this.suggestionsContainer = new JPanel();
        this.suggestionsContainer.setLayout(new BoxLayout(this.suggestionsContainer, BoxLayout.Y_AXIS));

        this.add(headerPanel, BorderLayout.NORTH);
        this.add(new JScrollPane(this.suggestionsContainer), BorderLayout.CENTER);
    }

    @Override
    public void stateChanged() {
        SpellcheckState state = this.spellcheckViewModel.getState();

        if (state.getErrorMessage() != null) {
            JOptionPane.showMessageDialog(this, state.getErrorMessage(),
                    "Spellcheck Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        this.setVisible(true);
        renderSuggestions(state.getSuggestions());
    }

    private void renderSuggestions(List<String> suggestions) {
        this.suggestionsContainer.removeAll();

        if (suggestions == null || suggestions.isEmpty()) {
            this.suggestionsContainer.add(new JLabel("No spelling errors found."));
        }
        else {
            for (String suggestion : suggestions) {
                this.suggestionsContainer.add(createSuggestionRow(suggestion));
            }
        }

        this.suggestionsContainer.revalidate();
        this.suggestionsContainer.repaint();
    }

    private JPanel createSuggestionRow(String suggestion) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));

        String[] parts = suggestion.split(" -> ");
        if (parts.length == 2) {
            String wrongWord = parts[0];
            String[] candidates = parts[1].split(", ");

            row.add(new JLabel(wrongWord + " ->"));

            JComboBox<String> candidateBox = new JComboBox<>(candidates);
            row.add(candidateBox);

            JButton acceptButton = new JButton("Accept");
            acceptButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    String chosen = (String) candidateBox.getSelectedItem();
                    if (chosen != null) {
                        replaceWord(wrongWord, chosen);
                    }
                    removeRow(row);
                }
            });
            row.add(acceptButton);
        }
        else {
            row.add(new JLabel(suggestion));
        }

        JButton ignoreButton = new JButton("Ignore");
        ignoreButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeRow(row);
            }
        });
        row.add(ignoreButton);

        return row;
    }

private void replaceWord(String wrongWord, String replacement) {
    String text = this.editorTextComponent.getText();
    Matcher matcher = Pattern.compile("\\b" + Pattern.quote(wrongWord) + "\\b").matcher(text);
    if (matcher.find()) {
        try {
            Document doc = this.editorTextComponent.getDocument();
            int start = matcher.start();
            int length = matcher.end() - start;

            AttributeSet attrs = null;
            if (doc instanceof StyledDocument) {
                attrs = ((StyledDocument) doc).getCharacterElement(start).getAttributes();
            }

            doc.remove(start, length);
            doc.insertString(start, replacement, attrs);
        }
        catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }
}

private void removeRow(JPanel row) {
    this.suggestionsContainer.remove(row);
    if (this.suggestionsContainer.getComponentCount() == 0) {
        this.suggestionsContainer.add(new JLabel("All suggestions resolved."));
    }
    this.suggestionsContainer.revalidate();
    this.suggestionsContainer.repaint();
}
}