package View.Workout_Views;

import View.Exercise_Views.ExerciseDisplay;
import interface_adapter.Routines_Access.RoutinesAccessViewModel;
import interface_adapter.Exercise_Access.ExerciseAccessState;
import interface_adapter.Exercise_Access.ExerciseAccessViewModel;
import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsController;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsViewModel;
import interface_adapter.Search_exercise.SearchExerciseController;
import interface_adapter.Search_exercise.SearchExerciseViewModel;
import interface_adapter.Workout.WorkoutDraftState;
import interface_adapter.Workout.WorkoutDraftViewModel;
import interface_adapter.Workout.WorkoutDraftViewModelListener;
import interface_adapter.Workout.Workout_Draft_Access.WorkoutDraftAccessController;
import interface_adapter.Workout.Workout_Draft_Add_Exercise.WorkoutDraftAddExerciseController;
import interface_adapter.Workout.Workout_Draft_Add_Exercise.WorkoutDraftAddExerciseState;
import interface_adapter.Workout.Workout_Draft_Add_Exercise.WorkoutDraftAddExerciseViewModel;
import interface_adapter.Workout.Workout_Draft_Discard.WorkoutDraftDiscardController;
import interface_adapter.Workout.Workout_Submit.WorkoutSubmitController;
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
    private final ExerciseAccessViewModel exerciseAccessViewModel;
    private final WorkoutDraftAddExerciseViewModel workoutDraftAddExerciseViewModel;
    private final JLabel heading = new JLabel();
    private final JButton backButton = new JButton("\u2190 Discard Workout");
    private final JPanel exerciseContainer = new JPanel();
    private final JButton addExerciseButton = new JButton("+ Add Exercise");
    private final JButton addRoutineButton = new JButton("+ Add Routine");
    private final JButton completeButton = new JButton("Complete Workout");
    private final WorkoutDraftAddExerciseView workoutDraftAddExerciseView;

    private WorkoutDraftAccessController workoutDraftAccessController = null;
    private WorkoutDraftDiscardController workoutDraftDiscardController = null;
    private WorkoutSubmitController workoutSubmitController;
    private boolean submitting;
    private boolean refreshing;
    private final JLabel submitError = new JLabel();

    public WorkoutDraftView(MasterViewManager masterViewManager,
                            WorkoutDraftViewModel workoutDraftViewModel,
                            WorkoutDraftAddExerciseViewModel workoutDraftAddExerciseViewModel,
                            ExerciseAccessViewModel exerciseAccessViewModel) {
        this.masterViewManager = masterViewManager;
        this.workoutDraftViewModel = workoutDraftViewModel;
        this.exerciseAccessViewModel = java.util.Objects.requireNonNull(exerciseAccessViewModel);
        this.workoutDraftAddExerciseViewModel = workoutDraftAddExerciseViewModel;
        setLayout(new BorderLayout());

        JPanel mainContent = buildMainContent();

        workoutDraftAddExerciseView = new WorkoutDraftAddExerciseView(workoutDraftViewModel, workoutDraftAddExerciseViewModel,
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
            completeButton.setEnabled(false);
            workoutDraftAddExerciseView.open(false);
            updateActionButtons();
        });
        addRoutineButton.addActionListener(event -> {
            if (!addRoutineButton.isEnabled() || !VIEW_NAME.equals(masterViewManager.getCurrentViewName())) return;
            // Leave the shared draft intact. This action is navigation only.
            masterViewManager.setState(RoutinesAccessViewModel.VIEW_NAME);
            masterViewManager.notifyViewChanged();
        });
        completeButton.addActionListener(event -> submitWorkout());
        masterViewManager.addListener(this);
        workoutDraftViewModel.addListener(this);
        stateChanged();
    }

    public void setWorkoutSubmitController(WorkoutSubmitController workoutSubmitController) {
        this.workoutSubmitController = java.util.Objects.requireNonNull(workoutSubmitController);
        updateActionButtons();
    }

    private void submitWorkout() {
        if (!completeButton.isEnabled() || submitting) return;
        submitting = true;
        submitError.setVisible(false);
        updateActionButtons();
        try {
            // The presenter publishes the completed workout and changes the card.
            workoutSubmitController.execute();
        } catch (RuntimeException exception) {
            // The supplied presenter currently throws on failure.
            submitError.setText("Unable to complete workout. Please try again.");
            submitError.setVisible(true);
            java.util.logging.Logger.getLogger(WorkoutDraftView.class.getName())
                    .log(java.util.logging.Level.WARNING, "Workout submission failed", exception);
        } finally {
            submitting = false;
            updateActionButtons();
            revalidate();
            repaint();
        }
    }

    private void updateActionButtons() {
        boolean available = !submitting && !workoutDraftAddExerciseView.isVisible()
                && workoutDraftViewModel.getState().getWorkoutDraft() != null
                && workoutDraftViewModel.getState().getWorkoutDraft().getWorkout() != null;
        addExerciseButton.setEnabled(available);
        addRoutineButton.setEnabled(available);
        backButton.setEnabled(available && workoutDraftDiscardController != null);
        completeButton.setEnabled(available && workoutSubmitController != null);
        for (Component component : exerciseContainer.getComponents()) {
            if (component instanceof JButton card) card.setEnabled(available);
        }
    }

    public void setWorkoutDraftAccessController(WorkoutDraftAccessController workoutDraftAccessController) {
        this.workoutDraftAccessController = workoutDraftAccessController;
    }

    public void setWorkoutDraftDiscardController(WorkoutDraftDiscardController workoutDraftDiscardController) {
        this.workoutDraftDiscardController = workoutDraftDiscardController;
        updateActionButtons();
    }

    public void setWorkoutDraftAddExerciseController(WorkoutDraftAddExerciseController workoutDraftAddExerciseController) {
        this.workoutDraftAddExerciseView.setWorkoutDraftAddExerciseController(workoutDraftAddExerciseController);
    }

    public void setSearchExerciseUseCase(SearchExerciseController searchExerciseController, SearchExerciseViewModel searchExerciseViewModel) {
        this.workoutDraftAddExerciseView.setSearchExerciseUseCase(searchExerciseController, searchExerciseViewModel);
    }

    public void setSearchExerciseInstructionsUseCase(SearchExerciseInstructionsController searchExerciseInstructionsController, SearchExerciseInstructionsViewModel searchExerciseInstructionsViewModel) {
        this.workoutDraftAddExerciseView.setSearchExerciseInstructionsUseCase(searchExerciseInstructionsController, searchExerciseInstructionsViewModel);
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(PAGE_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        String headerString = " ";
        if (workoutDraftViewModel.getState().getWorkoutDraft() != null
                && workoutDraftViewModel.getState().getWorkoutDraft().getWorkout() != null) {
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

        // Match the rounded split action bar on the workout homepage.
        JPanel actions = new JPanel(new GridLayout(1, 3, 1, 0)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                copy.setColor(ACCENT);
                copy.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                copy.setColor(new Color(255, 255, 255, 150));
                for (int i = 1; i < 3; i++) {
                    int x = i * getWidth() / 3;
                    copy.drawLine(x, 8, x, getHeight() - 8);
                }
                copy.dispose();
            }
        };
        actions.setOpaque(false);
        actions.setPreferredSize(new Dimension(360, 58));
        // Two-line labels fit narrower windows with three segments.
        addExerciseButton.setText("<html><center>+ Add<br>Exercise</center></html>");
        addRoutineButton.setText("<html><center>+ Add<br>Routine</center></html>");
        completeButton.setText("<html><center>Complete<br>Workout</center></html>");
        addExerciseButton.getAccessibleContext().setAccessibleName("Add Exercise");
        addRoutineButton.getAccessibleContext().setAccessibleName("Add Routine");
        completeButton.getAccessibleContext().setAccessibleName("Complete Workout");
        configureActionButton(addExerciseButton);
        configureActionButton(addRoutineButton);
        configureActionButton(completeButton);
        actions.add(addExerciseButton);
        actions.add(addRoutineButton);
        actions.add(completeButton);

        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setOpaque(false);
        submitError.setForeground(new Color(180, 30, 30));
        submitError.setVisible(false);
        footer.add(submitError, BorderLayout.NORTH);
        footer.add(actions, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        return content;
    }

    private void configureActionButton(JButton button) {
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 5, 8, 5));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Render each exercise in its original list order. */
    public void renderExercises(List<ExerciseData> exercises, List<String> uncommittedRoutineExercises) {
        exerciseContainer.removeAll();
        if (exercises == null || exercises.isEmpty()) {
            JLabel empty = new JLabel("No exercises recorded yet.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            exerciseContainer.add(empty);
            if (uncommittedRoutineExercises != null || uncommittedRoutineExercises.equals(List.of())) {
                int startIndex = 0;
                for (String exerciseName : uncommittedRoutineExercises) {
                    ExerciseData uncommittedRoutineExerciseData = new ExerciseData(exerciseName, 0, 0, 0);

                    JButton card =  createExerciseCard(uncommittedRoutineExerciseData);
                    card.addActionListener(event -> {
                        presetAddExerciseView(
                                uncommittedRoutineExerciseData,
                                startIndex);});
                    exerciseContainer.add(card);
                    exerciseContainer.add(Box.createVerticalStrut(12));
                }
            }
        } else {
            for (int i = 0; i < exercises.size(); i++) {
                final int exerciseIndex = i;
                final ExerciseData exercise = exercises.get(i);
                if (exercise == null) continue;

                JButton card = createExerciseCard(exercise);
                card.addActionListener(event -> openExercise(exercise, exerciseIndex));
                exerciseContainer.add(card);
                exerciseContainer.add(Box.createVerticalStrut(12));
            }
            // start at the next exercise index in exercise container
            int currentExerciseIndex = exercises.size();
            for (String exerciseName : uncommittedRoutineExercises) {
                ExerciseData uncommittedRoutineExerciseData = new ExerciseData(exerciseName, 0, 0, 0);

                JButton card =  createExerciseCard(uncommittedRoutineExerciseData);
                card.addActionListener(event -> {
                    presetAddExerciseView(
                            uncommittedRoutineExerciseData,
                            currentExerciseIndex - exercises.size());});
                exerciseContainer.add(card);
                exerciseContainer.add(Box.createVerticalStrut(12));
            }
        }
        updateActionButtons();
        exerciseContainer.revalidate();
        exerciseContainer.repaint();
    }

    private JButton createExerciseCard(ExerciseData exercise) {
        JButton card = new JButton(ExerciseDisplay.cardText(exercise)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                copy.setColor(getModel().isPressed() ? new Color(255, 225, 208)
                        : getModel().isRollover() ? new Color(255, 241, 233) : Color.WHITE);
                copy.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                if (isFocusOwner()) {
                    copy.setColor(ACCENT);
                    copy.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
                }
                copy.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setContentAreaFilled(false);
        card.setBorderPainted(false);
        card.setRolloverEnabled(true);
        card.setHorizontalAlignment(SwingConstants.LEFT);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setToolTipText("View exercise details");
        card.setPreferredSize(new Dimension(240, 112));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        return card;
    }

    private void presetAddExerciseView(ExerciseData uncommittedRoutineExercise, int index) {
        final WorkoutDraftAddExerciseState state = workoutDraftAddExerciseViewModel.getState();
        state.setExerciseName(uncommittedRoutineExercise.getName());
        workoutDraftAddExerciseView.setEraseIndex(index);
        workoutDraftAddExerciseView.open(true);
    }

    private void openExercise(ExerciseData exercise, int exerciseIndex) {
        if (submitting || workoutDraftAddExerciseView.isVisible()
                || !VIEW_NAME.equals(masterViewManager.getCurrentViewName())) return;

        ExerciseAccessState state = new ExerciseAccessState();
        state.setExercise(exercise);
        state.setExerciseIndex(exerciseIndex);
        state.setViewCaller(VIEW_NAME);
        exerciseAccessViewModel.setState(state);
        exerciseAccessViewModel.notifyStateChanged();

        masterViewManager.setState(ExerciseAccessViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();
    }

    private void closeAddExerciseView() {
        workoutDraftAddExerciseView.close();
        updateActionButtons();
        if (isShowing()) {
            addExerciseButton.requestFocusInWindow();
        }
    }

    @Override
    public void viewChanged() {
        // The add-exercise presenter notifies even when returning to this same card.
        closeAddExerciseView();
        submitError.setVisible(false);
        if (VIEW_NAME.equals(masterViewManager.getCurrentViewName())
                && workoutDraftAccessController != null && !refreshing) {
            // Retrieve the current draft even if the ViewModel has not been populated yet.
            refreshing = true;
            try {
                workoutDraftAccessController.execute();
            } finally {
                refreshing = false;
            }
        }
    }

    @Override
    public void stateChanged() {
        final WorkoutDraftState state = workoutDraftViewModel.getState();
        if (state.getWorkoutDraft() != null && state.getWorkoutDraft().getWorkout() != null) {
            heading.setText(state.getWorkoutDraft().getWorkout().getName());
            List<ExerciseData> exercises = state.getWorkoutDraft().getWorkout().getExercises();
            List<String> uncommittedRoutineExercises = state.getUncommittedRoutineExercises();
            renderExercises(exercises == null ? List.of() : exercises, uncommittedRoutineExercises == null ? List.of() : uncommittedRoutineExercises);
        } else {
            heading.setText("Workout");
            renderExercises(List.of(), List.of());
        }
        updateActionButtons();
    }
}
