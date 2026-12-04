package view;

import interface_adapter.ViewSwitchController;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.saved_queries.SavedQueriesController;
import interface_adapter.saved_queries.SavedQueriesState;
import interface_adapter.saved_queries.SavedQueriesViewModel;

import javax.swing.*;
import java.awt.*;

/**
 * Displays the user's saved observations and allows the user
 * to select an observation to view its details.
 */
public class SavedQueriesView extends JPanel {

    private final SavedQueriesViewModel viewModel;
    private SavedQueriesController savedQueriesController;
    private ViewSwitchController viewSwitchController;

    private final DefaultListModel<String> listModel =
            new DefaultListModel<>();

    private final JList<String> results = new JList<>(listModel);
    private final JTextArea details = new JTextArea();
    private final JLabel message = new JLabel();

    private boolean updating;

    /**
     * Creates a SavedQueriesView with the given view model.
     * @param viewModel The view model containing the display information.
     */
    public SavedQueriesView(SavedQueriesViewModel viewModel) {
        this.viewModel = viewModel;

        setLayout(new BorderLayout());

        JLabel title = new JLabel("Saved Queries");
        JButton back = new JButton("Back");

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(back, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        results.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);

        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(results),
                new JScrollPane(details));

        split.setResizeWeight(0.4);

        add(split, BorderLayout.CENTER);
        add(message, BorderLayout.SOUTH);

        back.addActionListener(event -> {
            viewModel.clear();
            viewSwitchController.switchTo(LoggedInViewModel.USER_VIEW_NAME);
        });

        results.addListSelectionListener(event -> {
            if (!updating && !event.getValueIsAdjusting()
                    && results.getSelectedIndex() >= 0) {
                savedQueriesController.select(results.getSelectedIndex());
            }
        });

        viewModel.addListener(this::stateChanged);
        stateChanged();
    }

    /**
     * Sets the controller for the saved queries use case.
     * @param savedQueriesController The controller of the saved queries use case.
     */
    public void setSavedQueriesController(SavedQueriesController savedQueriesController) {
        this.savedQueriesController = savedQueriesController;
    }

    /**
     * Sets the controller used to switch between views.
     * @param viewSwitchController The navigation controller.
     */
    public void setViewSwitchController(ViewSwitchController viewSwitchController) {
        this.viewSwitchController = viewSwitchController;
    }

    /**
     * Updates the displayed list, selected observation and message
     * when the state of the view model changes.
     * Prevents selection events from executing the use case again
     * while the view is being updated.
     */
    private void stateChanged() {
        SavedQueriesState state = viewModel.getState();

        updating = true;

        try {
            listModel.clear();

            for (String summary : state.getSummaries()) {
                listModel.addElement(summary);
            }

            results.setSelectedIndex(state.getSelectedIndex());
            details.setText(state.getDetails());
            details.setCaretPosition(0);
            message.setText(state.getMessage());
        }
        finally {
            updating = false;
        }
    }
}