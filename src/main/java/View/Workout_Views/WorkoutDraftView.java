package View.Workout_Views;

import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Workout.WorkoutDraftState;
import interface_adapter.Workout.WorkoutDraftViewModel;
import interface_adapter.Workout.WorkoutDraftViewModelListener;
import interface_adapter.Workout.Workout_Draft_Access.WorkoutDraftAccessController;
import interface_adapter.Workout.Workout_Draft_Add_Exercise.WorkoutDraftAddExerciseController;
import interface_adapter.Workout.Workout_Draft_Add_Exercise.WorkoutDraftAddExerciseViewModel;
import interface_adapter.Workout.Workout_Draft_Discard.WorkoutDraftDiscardController;
import use_case.log_workout.ExerciseData;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class WorkoutDraftView extends JPanel implements MasterViewListener, WorkoutDraftViewModelListener {

    public static final String VIEW_NAME = "workout draft";

    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);

    private final MasterViewManager masterViewManager;
    private final WorkoutDraftViewModel workoutDraftViewModel;
    private final JLabel heading = new JLabel();
    private final JButton backButton = new JButton("\u2190 Back");
    private final JPanel exerciseContainer = new JPanel();
    private final JButton addExerciseButton = new JButton("+ Add Exercise");
    private final WorkoutDraftAddExerciseView workoutDraftAddExerciseView;

    private WorkoutDraftAccessController workoutDraftAccessController = null;
    private WorkoutDraftDiscardController workoutDraftDiscardController = null;

    public WorkoutDraftView(MasterViewManager masterViewManager,
                              WorkoutDraftViewModel workoutDraftViewModel,
                              WorkoutDraftAddExerciseViewModel workoutDraftAddExerciseViewModel) {
        this.masterViewManager = masterViewManager;
        this.workoutDraftViewModel = workoutDraftViewModel;
        setLayout(new BorderLayout());

        JPanel mainContent = buildMainContent();

        workoutDraftAddExerciseView = new WorkoutDraftAddExerciseView(workoutDraftAddExerciseViewModel,
                this::closeAddExerciseView);

        // Both children fill the same area; the palette layer is on top.
        JLayeredPane layers = new JLayeredPane() {
            @Override
            public void doLayout() {
                mainContent.setBounds(0, 0, getWidth(), getHeight());
                workoutDraftAddExerciseView.setBounds(0, 0, getWidth(), getHeight());
            }

            @Override
            public Dimension getPreferredSize() {
                return mainContent.getPreferredSize();
            }
        };
        layers.add(mainContent, JLayeredPane.DEFAULT_LAYER);
        layers.add(workoutDraftAddExerciseView, JLayeredPane.PALETTE_LAYER);
        add(layers, BorderLayout.CENTER);

        addExerciseButton.addActionListener(event -> {
            addExerciseButton.setEnabled(false);
            backButton.setEnabled(false);
            workoutDraftAddExerciseView.open();
        });
        masterViewManager.addListener(this);
        workoutDraftViewModel.addListener(this);
        stateChanged();
    }

    public void setWorkoutDraftAccessController(WorkoutDraftAccessController workoutDraftAccessController) {
        this.workoutDraftAccessController = workoutDraftAccessController;
    }

    public void setWorkoutDraftDiscardController(WorkoutDraftDiscardController workoutDraftDiscardController) {
        this.workoutDraftDiscardController = workoutDraftDiscardController;
    }

    public void setWorkoutDraftAddExerciseController(WorkoutDraftAddExerciseController workoutDraftAddExerciseController) {
        this.workoutDraftAddExerciseView.setWorkoutDraftAddExerciseController(workoutDraftAddExerciseController);
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(PAGE_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        String headerString = " ";
        if (workoutDraftViewModel.getState().getWorkoutDraft() != null) {
            headerString =  workoutDraftViewModel.getState().getWorkoutDraft().getWorkout().getName();
        }
        heading.setText(headerString);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        // Stack the navigation row above the routine title.
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);

        JPanel navigationRow = new JPanel(new BorderLayout());
        navigationRow.setOpaque(false);
        backButton.setForeground(ACCENT);
        backButton.setContentAreaFilled(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setToolTipText("Cancel Workout");
        backButton.addActionListener(event -> {
            workoutDraftDiscardController.execute();
        });
        navigationRow.add(backButton, BorderLayout.WEST);

        header.add(navigationRow, BorderLayout.NORTH);
        header.add(heading, BorderLayout.CENTER);
        content.add(header, BorderLayout.NORTH);

        exerciseContainer.setLayout(new BoxLayout(exerciseContainer, BoxLayout.Y_AXIS));
        exerciseContainer.setBackground(PAGE_BACKGROUND);
        JScrollPane scrollPane = new JScrollPane(exerciseContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        content.add(scrollPane, BorderLayout.CENTER);

        addExerciseButton.setPreferredSize(new Dimension(200, 48));
        addExerciseButton.setBackground(ACCENT);
        addExerciseButton.setForeground(Color.WHITE);
        addExerciseButton.putClientProperty("JButton.buttonType", "roundRect");
        content.add(addExerciseButton, BorderLayout.SOUTH);
        return content;
    }

    /** Render display names from exercise-list presenter/view model. */
    public void renderExercises(List<ExerciseData> exercises) {
        exerciseContainer.removeAll();
        if (exercises.isEmpty()) {
            JLabel empty = new JLabel("No exercises yet.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            exerciseContainer.add(empty);
        }
        // TODO: Make clickable
        for (ExerciseData exercise : exercises) {
            String exerciseName = exercise.getName();
            JPanel card = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D copy = (Graphics2D) g.create();
                    copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    copy.setColor(Color.WHITE);
                    copy.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                    copy.dispose();
                    super.paintComponent(g);
                }
            };
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
            card.setPreferredSize(new Dimension(240, 72));
            card.add(new JLabel(exerciseName), BorderLayout.CENTER);
            exerciseContainer.add(card);
            exerciseContainer.add(Box.createVerticalStrut(12));
        }
        exerciseContainer.revalidate();
        exerciseContainer.repaint();
    }

    private void closeAddExerciseView() {
        workoutDraftAddExerciseView.close();
        addExerciseButton.setEnabled(true);
        backButton.setEnabled(true);
        if (isShowing()) {
            addExerciseButton.requestFocusInWindow();
        }
    }

    @Override
    public void viewChanged() {
        // The add-exercise presenter notifies even when returning to this same card.
        closeAddExerciseView();
        if (VIEW_NAME.equals(masterViewManager.getCurrentViewName())
                && workoutDraftAccessController != null) {
            String workoutName = workoutDraftViewModel.getState().getWorkoutDraft().getWorkout().getName();
            if (workoutName != null && !workoutName.isBlank()) {
                workoutDraftAccessController.execute();
            }
        }
    }

    @Override
    public void stateChanged() {
        // Update the persistent heading and exercise cards from the new state.
        // Edgecase: on first app build the workoutDraft state will be null, so do nothing.
        if (workoutDraftViewModel.getState().getWorkoutDraft() != null) {
            final WorkoutDraftState state = workoutDraftViewModel.getState();
            heading.setText(state.getWorkoutDraft().getWorkout().getName());
            renderExercises(state.getWorkoutDraft().getWorkout().getExercises() == null ? List.of() : state.getWorkoutDraft().getWorkout().getExercises());
        }
    }
}



