/*
package View;

import interface_adapter.Log_Workout.WorkoutDraftViewModelListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Log_Workout.WorkoutDraftViewModel;
import interface_adapter.Log_Workout.UseRoutineController;
import interface_adapter.Log_Workout.SearchExerciseController;
import interface_adapter.Log_Workout.AddExerciseController;
import use_case.log_workout.ExerciseData;
import use_case.log_workout.WorkoutData;
import use_case.log_workout.WorkoutDraftData;

import java.util.List;

import javax.swing.*;
import java.awt.*;

// TODO: REFACTOR VIEW
public class WorkoutDraftView extends JPanel implements WorkoutDraftViewModelListener {

    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);

    private final WorkoutDraftViewModel viewModel;
    private final JLabel workoutNameLabel = new JLabel();
    private final JPanel exerciseContainer = new JPanel();
    private final JButton useRoutineButton = new JButton("Use a Routine");
    private UseRoutineController useRoutineController;

    private SearchExerciseController searchExerciseController;
    private AddExerciseController addExerciseController;

    private final JTextField exerciseSearchField = new JTextField(20);
    private final JButton searchExerciseButton = new JButton("Search");
    private final JPanel searchResultsContainer = new JPanel();

    public WorkoutDraftView(
            MasterViewManager masterViewManager,
            WorkoutDraftViewModel viewModel,
            UseRoutineController useRoutineController) {

        this.viewModel = viewModel;
        this.useRoutineController = useRoutineController;
        viewModel.addListener(this);

        setLayout(new BorderLayout(0, 20));
        setBackground(PAGE_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel heading = new JLabel("Workout Editor");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));

        workoutNameLabel.setFont(
                workoutNameLabel.getFont().deriveFont(Font.BOLD, 20f));

        exerciseContainer.setLayout(
                new BoxLayout(exerciseContainer, BoxLayout.Y_AXIS));
        exerciseContainer.setBackground(PAGE_BACKGROUND);

        searchResultsContainer.setLayout(
                new BoxLayout(searchResultsContainer, BoxLayout.Y_AXIS));
        searchResultsContainer.setBackground(PAGE_BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(exerciseContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JButton backButton = new JButton("Back to Routines");
        backButton.setPreferredSize(new Dimension(200, 48));
        backButton.setBackground(ACCENT);
        backButton.setForeground(Color.WHITE);

        backButton.addActionListener(event -> {
            masterViewManager.setState("routine access");
            masterViewManager.notifyViewChanged();
        });

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(PAGE_BACKGROUND);
        topPanel.add(heading);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(workoutNameLabel);
        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(useRoutineButton);
        useRoutineButton.addActionListener(event -> {
            // Routine selection will be implemented here.
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(PAGE_BACKGROUND);

        searchPanel.add(new JLabel("Search for an exercise:"));
        searchPanel.add(exerciseSearchField);
        searchPanel.add(searchExerciseButton);

        searchExerciseButton.addActionListener(event -> {
            if (searchExerciseController != null) {
                searchExerciseController.execute(exerciseSearchField.getText());
            }
        });

        topPanel.add(Box.createVerticalStrut(12));
        topPanel.add(searchPanel);
        topPanel.add(searchResultsContainer);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(backButton, BorderLayout.SOUTH);

        renderWorkout();
    }

    /**
     * Renders the current workout draft and its exercises.
     */
/*
    public void renderWorkout() {
        exerciseContainer.removeAll();

        WorkoutDraftData draft = viewModel.getWorkoutDraft();

        if (draft == null) {
            workoutNameLabel.setText("No workout loaded.");
        } else {
            WorkoutData workout = draft.getWorkout();
            workoutNameLabel.setText(workout.getName());

            for (ExerciseData exercise : workout.getExercises()) {
                JPanel exercisePanel = new JPanel();
                exercisePanel.setLayout(
                        new BoxLayout(exercisePanel, BoxLayout.Y_AXIS));
                exercisePanel.setBackground(Color.WHITE);
                exercisePanel.setBorder(
                        BorderFactory.createEmptyBorder(12, 16, 12, 16));
                exercisePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
                exercisePanel.setMaximumSize(
                        new Dimension(Integer.MAX_VALUE, 110));

                JLabel nameLabel = new JLabel(exercise.getName());
                nameLabel.setFont(
                        nameLabel.getFont().deriveFont(Font.BOLD, 16f));

                JLabel detailsLabel = new JLabel(
                        "Sets: " + exercise.getSets()
                                + " | Reps/Distance: " + exercise.getRepsOrDistance()
                                + " | Weight/Time: " + exercise.getWeightOrTime());

                exercisePanel.add(nameLabel);
                exercisePanel.add(Box.createVerticalStrut(8));
                exercisePanel.add(detailsLabel);

                exerciseContainer.add(exercisePanel);
                exerciseContainer.add(Box.createVerticalStrut(12));
            }
        }

        exerciseContainer.revalidate();
        exerciseContainer.repaint();
    }

    /**
     * Displays the exercise names returned by the search exercise use case.
     * Each result is displayed as a button that allows the user to add
     * the selected exercise to the current workout draft.
     */
/*
    private void renderSearchResults() {
        searchResultsContainer.removeAll();

        for (String exerciseName : viewModel.getExerciseSearchResults()) {
            JButton exerciseButton = new JButton(exerciseName);
            exerciseButton.setAlignmentX(Component.LEFT_ALIGNMENT);

            exerciseButton.addActionListener(event -> {
                if (addExerciseController != null) {
                    addExerciseController.execute(exerciseName);
                }
            });

            searchResultsContainer.add(exerciseButton);
        }

        searchResultsContainer.revalidate();
        searchResultsContainer.repaint();
    }

    @Override
    public void stateChanged() {
        renderWorkout();
        renderSearchResults();
    }

    public void setUseRoutineController(UseRoutineController useRoutineController) {
        this.useRoutineController = useRoutineController;
    }

    public void setSearchExerciseController(SearchExerciseController searchExerciseController) {
        this.searchExerciseController = searchExerciseController;
    }

    public void setAddExerciseController(AddExerciseController addExerciseController) {
        this.addExerciseController = addExerciseController;
    }

    /**
     * Uses the selected routine to update the current workout draft.
     *
     * @param routineId the ID of the selected routine
     * @param routineName the name of the selected routine
     */
/*
    public void useRoutine(String routineId, String routineName) {
        boolean changeWorkoutName = false;

        if (viewModel.getWorkoutDraft() != null) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Would you like to change your workout name to \""
                            + routineName + "\"?",
                    "Change Workout Name",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.CLOSED_OPTION) {
                return;
            }

            changeWorkoutName = (choice == JOptionPane.YES_OPTION);
        }

        if (useRoutineController != null) {
            useRoutineController.execute(routineId, changeWorkoutName);
        }
    }
}
*/