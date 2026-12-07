package View.Workout_History_Views;

import View.GlobalNavigationBar;
import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Workout_History_Search.WorkoutHistorySearchController;
import interface_adapter.Workout_History_Search.WorkoutHistorySearchState;
import interface_adapter.Workout_History_Search.WorkoutHistorySearchViewModel;
import interface_adapter.Workout_History_Search.WorkoutHistorySearchViewModelListener;
import use_case.workout_history.WorkoutEntry;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;

/** Main history page; search and sorting are performed by the history use case. */
public final class WorkoutHistoryView extends JPanel
        implements MasterViewListener, WorkoutHistorySearchViewModelListener {
    public static final String VIEW_NAME = WorkoutHistorySearchViewModel.VIEW_NAME;
    private final MasterViewManager manager;
    private final WorkoutHistorySearchViewModel viewModel;
    private final WorkoutHistoryWorkoutAccessView workoutAccessView;
    private final JTextField searchField = new JTextField();
    private final JButton searchButton = new JButton(WorkoutHistorySearchViewModel.SEARCH_BUTTON_LABEL);
    private final JToggleButton orderToggle = new JToggleButton("Newest first", false);
    private final JPanel workoutContainer = HistoryViewSupport.listPanel();
    private final JScrollPane workoutScroll = HistoryViewSupport.scroll(workoutContainer);
    private final JLabel errorLabel = HistoryViewSupport.secondary(" ");
    private WorkoutHistorySearchController controller;
    private boolean searching;
    private String lastViewName = "";
    // Preserve the last submitted query, rather than applying unsubmitted text on return.
    private String appliedQuery;
    private boolean appliedAscending;

    public WorkoutHistoryView(MasterViewManager manager, WorkoutHistorySearchViewModel viewModel,
                              WorkoutHistoryWorkoutAccessView workoutAccessView) {
        this.manager = Objects.requireNonNull(manager);
        this.viewModel = Objects.requireNonNull(viewModel);
        this.workoutAccessView = Objects.requireNonNull(workoutAccessView);
        setLayout(new BorderLayout());
        setBackground(HistoryViewSupport.PAGE);
        JPanel page = HistoryViewSupport.page();
        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(HistoryViewSupport.heading(WorkoutHistorySearchViewModel.HEADER_LABEL), BorderLayout.NORTH);

        searchField.putClientProperty("JTextField.placeholderText", "Search workouts or exercises");
        searchField.getAccessibleContext().setAccessibleName("Search workout history");
        searchField.setMinimumSize(new Dimension(60, 36));
        searchButton.setBackground(HistoryViewSupport.ACCENT);
        searchButton.setForeground(Color.WHITE);
        searchButton.setPreferredSize(new Dimension(70, 38));
        searchButton.putClientProperty("JButton.buttonType", "roundRect");
        orderToggle.setPreferredSize(new Dimension(110, 38));
        orderToggle.putClientProperty("JButton.buttonType", "roundRect");
        orderToggle.setToolTipText("Toggle between newest and oldest workouts first");
        orderToggle.getAccessibleContext().setAccessibleDescription("Selected means oldest first (ascending date order).");
        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchActions.setOpaque(false);
        searchActions.add(searchButton);
        searchActions.add(orderToggle);
        JPanel searchRow = new JPanel(new BorderLayout(6, 0));
        searchRow.setOpaque(false);
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchActions, BorderLayout.EAST);
        header.add(searchRow, BorderLayout.CENTER);
        errorLabel.setForeground(new Color(180, 30, 30));
        errorLabel.setVisible(false);
        header.add(errorLabel, BorderLayout.SOUTH);
        page.add(header, BorderLayout.NORTH);
        page.add(workoutScroll, BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);
        add(new GlobalNavigationBar(manager, VIEW_NAME), BorderLayout.SOUTH);

        searchButton.addActionListener(event -> submitSearch());
        searchField.addActionListener(event -> submitSearch());
        orderToggle.addActionListener(event -> {
            orderToggle.setText(orderToggle.isSelected() ? "Oldest first" : "Newest first");
            submitSearch();
        });
        manager.addListener(this);
        viewModel.addListener(this);
        updateControls();
        stateChanged();
    }

    public void setWorkoutHistorySearchController(WorkoutHistorySearchController controller) {
        this.controller = Objects.requireNonNull(controller);
        updateControls();
        if (VIEW_NAME.equals(manager.getCurrentViewName())) {
            runSearch(appliedQuery, appliedAscending);
        }
    }

    private void updateControls() {
        boolean enabled = controller != null && !searching;
        searchButton.setEnabled(enabled);
        orderToggle.setEnabled(enabled);
        searchField.setEnabled(enabled);
    }

    private void submitSearch() {
        String query = searchField.getText().strip();
        runSearch(query.isEmpty() ? null : query, orderToggle.isSelected());
    }

    private void runSearch(String query, boolean ascending) {
        if (controller == null || searching || !VIEW_NAME.equals(manager.getCurrentViewName())) return;
        searching = true;
        appliedQuery = query;
        appliedAscending = ascending;
        updateControls();
        try {
            controller.execute(query, ascending);
            workoutScroll.getVerticalScrollBar().setValue(0);
        } finally {
            searching = false;
            updateControls();
        }
    }

    @Override public void viewChanged() {
        String current = manager.getCurrentViewName();
        String previous = lastViewName;
        lastViewName = current;
        // Only refresh on entry from another main page, not on presenter notifications
        // or on return from the workout detail page (which preserves the list and scroll position).
        if (VIEW_NAME.equals(current) && !VIEW_NAME.equals(previous)
                && !WorkoutHistoryWorkoutAccessView.VIEW_NAME.equals(previous) && !searching) {
            runSearch(appliedQuery, appliedAscending);
        }
    }

    @Override public void stateChanged() {
        WorkoutHistorySearchState state = viewModel.getState();
        String error = state.getErrorMessage();
        errorLabel.setText(error == null ? " " : error);
        errorLabel.setVisible(error != null && !error.isBlank());
        // An unsuccessful search must not present old results as matching the new query.
        renderWorkouts(errorLabel.isVisible() ? null : state.getHistory());
        revalidate();
        repaint();
    }

    /** Preserve the interactor's date ordering; do not sort or filter again here. */
    public void renderWorkouts(List<WorkoutEntry> workouts) {
        workoutContainer.removeAll();
        if (workouts == null || workouts.isEmpty()) {
            if (!errorLabel.isVisible()) {
                HistoryViewSupport.empty(workoutContainer, workouts == null
                        ? "No workouts loaded yet." : "No matching workouts.");
            }
        } else {
            for (WorkoutEntry workout : workouts) {
                JButton card = HistoryViewSupport.card(workout.getName(),
                        HistoryViewSupport.date(workout.getDate()),
                        HistoryViewSupport.count(workout.getExercises().size()));
                card.addActionListener(event -> {
                    workoutAccessView.setWorkout(workout);
                    HistoryViewSupport.navigate(manager, WorkoutHistoryWorkoutAccessView.VIEW_NAME);
                });
                HistoryViewSupport.addCard(workoutContainer, card);
            }
        }
        workoutContainer.revalidate();
        workoutContainer.repaint();
    }
}
