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

    private final DefaultListModel<String> listModel =
            new DefaultListModel<>();

    private final JList<String> results = new JList<>(listModel);
    private final JTextArea details = new JTextArea();
    private final JLabel message = new JLabel();

    private boolean updating;

    /**
     * Creates a SavedQueriesView with the given view model,
     * controller and navigation controller.
     * @param viewModel The view model containing the display information.
     * @param controller The controller of the saved queries use case.
     * @param navigation The controller used to switch between views.
     */
    public SavedQueriesView(SavedQueriesViewModel viewModel,
                            SavedQueriesController controller,
                            ViewSwitchController navigation) {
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
            navigation.switchTo(LoggedInViewModel.USER_VIEW_NAME);
        });

        results.addListSelectionListener(event -> {
            if (!updating && !event.getValueIsAdjusting()
                    && results.getSelectedIndex() >= 0) {
                controller.select(results.getSelectedIndex());
            }
        });

        viewModel.addListener(this::stateChanged);
        stateChanged();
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