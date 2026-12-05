/*
package View;

import entity.Exercise;
import entity.Workout;
import entity.WorkoutDraft;
import interface_adapter.Log_Workout.WorkoutDraftViewModelListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Log_Workout.WorkoutDraftViewModel;
import interface_adapter.Log_Workout.UseRoutineController;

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

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(backButton, BorderLayout.SOUTH);

        renderWorkout();
    }

    public void renderWorkout() {
        exerciseContainer.removeAll();

        WorkoutDraft draft = viewModel.getWorkoutDraft();

        if (draft == null) {
            workoutNameLabel.setText("No workout loaded.");
        } else {
            Workout workout = draft.getWorkout();
            workoutNameLabel.setText(workout.getName());

            for (Exercise exercise : workout.getExercises()) {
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
                                + " | Reps/Time: " + exercise.getRepsOrTime()
                                + " | Weight/Pace: " + exercise.getWeightOrPace());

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

    @Override
    public void stateChanged() {
        renderWorkout();
    }

    public void setUseRoutineController(UseRoutineController useRoutineController) {
        this.useRoutineController = useRoutineController;
    }
}
*/