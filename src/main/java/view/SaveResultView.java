package view;

import entity.Library;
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
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;

/**
 * The strip under the quiz result: a save message, a View past results button, and the past results.
 * One panel shared by two use cases (save result and view history).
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

        // View past results button -> view history controller
        historyButton.addActionListener(e -> historyController.execute(username));

        JLabel listLabel = new JLabel("Past results");
        JScrollPane historyScroll = new JScrollPane(historyList);
        historyScroll.setPreferredSize(new Dimension(LIST_WIDTH, LIST_HEIGHT));
        historyScroll.setMaximumSize(new Dimension(LIST_WIDTH, LIST_HEIGHT));

        // Transparent, so the library colour behind it shows through
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[] {messageLabel, historyButton, listLabel, historyScroll}) {
            c.setAlignmentX(Component.CENTER_ALIGNMENT);
            add(c);
            add(Box.createVerticalStrut(GAP));
        }
    }

    public void setUsername(String username) {
        this.username = username;
    }

    /** Save my result -> save result controller. */
    public void save(List<Integer> chosenIndices, Library matchedLibrary) {
        saveController.execute(username, chosenIndices, matchedLibrary);
    }

    /** Clears the message and past results, e.g. when the quiz is retaken. */
    public void reset() {
        messageLabel.setText(" ");
        historyRows.clear();
    }

    // presenter -> firePropertyChanged() -> callback -> this
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (evt.getSource() == saveViewModel) {
            if (saveViewModel.getError() != null) {
                showMessage(saveViewModel.getError(), ERROR);
            } else {
                showMessage(saveViewModel.getMessage(), SUCCESS);   // Thank you message
            }
        } else if (evt.getSource() == historyViewModel) {
            historyRows.clear();
            if (historyViewModel.getError() != null) {
                showMessage(historyViewModel.getError(), ERROR);   // Blank name / no results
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
