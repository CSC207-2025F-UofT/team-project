package view;

import entity.Library;
import interface_adapter.save_result.SaveResultController;
import interface_adapter.save_result.SaveResultViewModel;
import interface_adapter.view_history.ViewHistoryController;
import interface_adapter.view_history.ViewHistoryViewModel;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import entity.QuizResult;
import java.awt.event.ActionListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Shown after the quiz: name box, Save and View history buttons, a message, and past results.
 * One panel shared by two use cases (save result and view history).
 */
public class SaveResultView extends JPanel implements PropertyChangeListener {
    private final SaveResultViewModel saveViewModel;
    private final ViewHistoryViewModel historyViewModel;

    private final JTextField nameField = new JTextField(15);
    private final JButton saveButton = new JButton("Save");
    private final JButton historyButton = new JButton("View history");
    private final JButton findMatchesButton =
            new JButton("Find my matches");
    private final JLabel messageLabel = new JLabel(" ");
    private final DefaultListModel<String> historyRows = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyRows);

    // Set by take quiz before the user presses Save
    private List<Integer> chosenIndices = List.of();
    private Library matchedLibrary;

    public SaveResultView(SaveResultViewModel saveViewModel, SaveResultController saveController,
                          ViewHistoryViewModel historyViewModel, ViewHistoryController historyController) {
        this.saveViewModel = saveViewModel;
        this.historyViewModel = historyViewModel;
        saveViewModel.addPropertyChangeListener(this);
        historyViewModel.addPropertyChangeListener(this);

        JPanel namePanel = new JPanel();
        namePanel.add(new JLabel("Name:"));
        namePanel.add(nameField);

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(saveButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(findMatchesButton);
        findMatchesButton.setEnabled(false);

        // Save button -> save result controller
        saveButton.addActionListener(e ->
                saveController.execute(nameField.getText(), chosenIndices, matchedLibrary));

        // View history button -> view history controller (reuses the typed name)
        historyButton.addActionListener(e -> historyController.execute(nameField.getText()));

        nameField.getDocument().addDocumentListener(
                new DocumentListener() {
                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        invalidateSavedResult();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        invalidateSavedResult();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        invalidateSavedResult();
                    }
                });

        JScrollPane historyScroll = new JScrollPane(historyList);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Past results"));
        historyScroll.setPreferredSize(new Dimension(320, 150));

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        for (Component c : new Component[] {namePanel, buttonPanel, messageLabel, historyScroll}) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.CENTER_ALIGNMENT);
            add(c);
        }
    }

    public void setResult(List<Integer> chosenIndices,
                          Library matchedLibrary) {
        this.chosenIndices = chosenIndices;
        this.matchedLibrary = matchedLibrary;

        invalidateSavedResult();
    }

    public void addFindMatchesListener(ActionListener listener) {
        findMatchesButton.addActionListener(listener);
    }

    private void invalidateSavedResult() {
        saveViewModel.setSavedResult(null);
        saveViewModel.setMessage("");
        messageLabel.setText(" ");
        findMatchesButton.setEnabled(false);
    }

    public QuizResult getSavedResult() {
        return saveViewModel.getSavedResult();
    }

    // presenter -> firePropertyChanged() -> callback -> this
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getSource() == saveViewModel) {
            findMatchesButton.setEnabled(
                    saveViewModel.getSavedResult() != null
                            && saveViewModel.getError() == null);
            if (saveViewModel.getError() != null) {
                messageLabel.setText(saveViewModel.getError());   // Throw warning
            } else {
                messageLabel.setText(saveViewModel.getMessage()); // Thank you message
            }
        } else if (evt.getSource() == historyViewModel) {
            historyRows.clear();
            if (historyViewModel.getError() != null) {
                messageLabel.setText(historyViewModel.getError()); // Blank name / no results
            } else {
                messageLabel.setText(" ");
                for (String row : historyViewModel.getRows()) {
                    historyRows.addElement(row);
                }
            }
        }
    }
}
