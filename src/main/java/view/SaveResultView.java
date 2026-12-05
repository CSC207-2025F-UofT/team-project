package view;

import entity.Library;
import entity.QuizResult;
import interface_adapter.save_result.SaveResultController;
import interface_adapter.save_result.SaveResultViewModel;
import interface_adapter.view_history.ViewHistoryController;
import interface_adapter.view_history.ViewHistoryViewModel;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * The strip under the quiz result shows the save message, Find my matches, and past results.
 * The name comes from the home page; the Save my result button lives on the result screen.
 */
public class SaveResultView extends JPanel implements PropertyChangeListener {
    private static final Color SUCCESS = new Color(0x1F6B3A);
    private static final Color ERROR = new Color(0xA12B2B);
    private static final int GAP = 10;
    private static final int LIST_WIDTH = 380;
    private static final int LIST_HEIGHT = 110;

    private final SaveResultViewModel saveViewModel;
    private final ViewHistoryViewModel historyViewModel;
    private final SaveResultController saveController;

    private final JLabel messageLabel = new JLabel(" ");
    private final JButton historyButton = new JButton("View past results");
    private final JButton findMatchesButton = new JButton("Find my matches");
    private final DefaultListModel<String> historyRows = new DefaultListModel<>();
    private final JList<String> historyList = new JList<>(historyRows);

    // Entered on the home page
    private String username = "";

    public SaveResultView(SaveResultViewModel saveViewModel, SaveResultController saveController,
                          ViewHistoryViewModel historyViewModel, ViewHistoryController historyController) {
        this.saveViewModel = saveViewModel;
        this.historyViewModel = historyViewModel;
        this.saveController = saveController;
        saveViewModel.addPropertyChangeListener(this);
        historyViewModel.addPropertyChangeListener(this);

        historyButton.addActionListener(e -> historyController.execute(username));
        findMatchesButton.setEnabled(false);

        JLabel listLabel = new JLabel("Past results");
        JScrollPane historyScroll = new JScrollPane(historyList);
        historyScroll.setPreferredSize(new Dimension(LIST_WIDTH, LIST_HEIGHT));
        historyScroll.setMaximumSize(new Dimension(LIST_WIDTH, LIST_HEIGHT));

        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[] {messageLabel, findMatchesButton, historyButton, listLabel, historyScroll}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(c);
            add(Box.createVerticalStrut(GAP));
        }
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void addFindMatchesListener(ActionListener listener) {
        findMatchesButton.addActionListener(listener);
    }

    public QuizResult getSavedResult() {
        return saveViewModel.getSavedResult();
    }

    public void save(List<Integer> chosenIndices, Library matchedLibrary) {
        saveController.execute(username, chosenIndices, matchedLibrary);
    }

    public void reset() {
        saveViewModel.setSavedResult(null);
        saveViewModel.setError(null);
        saveViewModel.setMessage("");
        findMatchesButton.setEnabled(false);
        messageLabel.setText(" ");
        historyRows.clear();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getSource() == saveViewModel) {
            findMatchesButton.setEnabled(getSavedResult() != null && saveViewModel.getError() == null);
            if (saveViewModel.getError() != null) {
                showMessage(saveViewModel.getError(), ERROR);
            } else {
                showMessage(saveViewModel.getMessage(), SUCCESS);
            }
        } else if (evt.getSource() == historyViewModel) {
            historyRows.clear();
            if (historyViewModel.getError() != null) {
                showMessage(historyViewModel.getError(), ERROR);
            } else {
                for (String row : historyViewModel.getRows()) {
                    historyRows.addElement(row);
                }
            }
        }
    }

    private void showMessage(String text, Color colour) {
        messageLabel.setForeground(colour);
        messageLabel.setText(text);
    }
}