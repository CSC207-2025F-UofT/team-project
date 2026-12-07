package View.Exercise_Views;

import View.Workout_Views.WorkoutDraftView;
import View.Routine_Views.RoutineAccessView;
import interface_adapter.Routine_Editing.RoutineEditingViewModel;
import interface_adapter.Routine_Remove_Exercise.RoutineRemoveExerciseController;
import interface_adapter.Exercise_Access.ExerciseAccessState;
import interface_adapter.Exercise_Access.ExerciseAccessViewModel;
import interface_adapter.Exercise_Access.ExerciseAccessViewModelListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Workout.Workout_Draft_Delete_Exercise.WorkoutDraftDeleteExerciseController;
import use_case.log_workout.ExerciseData;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Shared details page; the originating view supplies the selected exercise. */
public class ExerciseAccessView extends JPanel implements ExerciseAccessViewModelListener {
    public static final String VIEW_NAME = ExerciseAccessViewModel.VIEW_NAME;
    private static final String ROUTINE_ACCESS_VIEW_NAME = RoutineAccessView.VIEW_NAME;
    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);
    private static final Color DELETE_COLOR = new Color(190, 43, 43);

    private final MasterViewManager masterViewManager;
    private final ExerciseAccessViewModel viewModel;
    private WorkoutDraftDeleteExerciseController workoutDraftDeleteExerciseController;
    private RoutineRemoveExerciseController routineRemoveExerciseController;

    private final JLabel heading = new JLabel("Exercise");
    private final JLabel setsValue = new JLabel("—");
    private final JLabel repsOrDistanceValue = new JLabel("—");
    private final JLabel weightOrTimeValue = new JLabel("—");
    private final JButton backButton = new JButton("\u2190 Back");
    private final JButton deleteButton = new JButton(ExerciseAccessViewModel.DELETE_BUTTON_LABEL);
    private final JLabel errorLabel = new JLabel(" ");
    private boolean deleting;

    public ExerciseAccessView(MasterViewManager masterViewManager,
                              ExerciseAccessViewModel viewModel) {
        this.masterViewManager = Objects.requireNonNull(masterViewManager);
        this.viewModel = Objects.requireNonNull(viewModel);
        setLayout(new BorderLayout(0, 20));
        setBackground(PAGE_BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        heading.putClientProperty("html.disable", Boolean.TRUE);
        backButton.setForeground(ACCENT);
        backButton.setContentAreaFilled(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(event -> goBack());

        JPanel navigationRow = new JPanel(new BorderLayout());
        navigationRow.setOpaque(false);
        navigationRow.add(backButton, BorderLayout.WEST);
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.add(navigationRow, BorderLayout.NORTH);
        header.add(heading, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(3, 1, 0, 14)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                copy.setColor(Color.WHITE);
                copy.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                copy.dispose();
            }
        };
        details.setOpaque(false);
        details.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        details.add(detailRow("Sets", setsValue));
        details.add(detailRow("Reps / Distance", repsOrDistanceValue));
        details.add(detailRow("Weight / Time", weightOrTimeValue));

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(details, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        deleteButton.setBackground(DELETE_COLOR);
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFont(deleteButton.getFont().deriveFont(Font.BOLD, 14f));
        deleteButton.setPreferredSize(new Dimension(200, 48));
        deleteButton.putClientProperty("JButton.buttonType", "roundRect");
        deleteButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        deleteButton.addActionListener(event -> deleteExercise());

        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setOpaque(false);
        errorLabel.setForeground(DELETE_COLOR);
        errorLabel.putClientProperty("html.disable", Boolean.TRUE);
        errorLabel.setVisible(false);
        footer.add(errorLabel, BorderLayout.NORTH);
        footer.add(deleteButton, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        viewModel.addListener(this);
        stateChanged();
    }

    private JPanel detailRow(String label, JLabel value) {
        JPanel row = new JPanel(new BorderLayout(0, 4));
        row.setOpaque(false);
        JLabel title = new JLabel(label);
        title.setForeground(new Color(100, 100, 100));
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));
        row.add(title, BorderLayout.NORTH);
        row.add(value, BorderLayout.CENTER);
        return row;
    }

    public void setWorkoutDraftDeleteExerciseController(
            WorkoutDraftDeleteExerciseController controller) {
        workoutDraftDeleteExerciseController = Objects.requireNonNull(controller);
        updateButtons();
    }

    private boolean routineCaller(String caller) {
        return ROUTINE_ACCESS_VIEW_NAME.equals(caller)
                || RoutineEditingViewModel.VIEW_NAME.equals(caller);
    }

    private boolean supportedCaller(String caller) {
        return WorkoutDraftView.VIEW_NAME.equals(caller) || routineCaller(caller);
    }

    private void goBack() {
        String caller = viewModel.getState().getViewCaller();
        if (deleting || !VIEW_NAME.equals(masterViewManager.getCurrentViewName())
                || !supportedCaller(caller)) return;
        masterViewManager.setState(caller);
        masterViewManager.notifyViewChanged();
    }

    public void setRoutineRemoveExerciseController(RoutineRemoveExerciseController controller) {
        routineRemoveExerciseController = Objects.requireNonNull(controller);
        updateButtons();
    }

    private void deleteExercise() {
        if (!deleteButton.isEnabled() || deleting
                || !VIEW_NAME.equals(masterViewManager.getCurrentViewName())) return;
        ExerciseAccessState state = viewModel.getState();
        deleting = true;
        errorLabel.setVisible(false);
        updateButtons();
        try {
            if (WorkoutDraftView.VIEW_NAME.equals(state.getViewCaller())) {
                workoutDraftDeleteExerciseController.execute(state.getExerciseIndex());
            } else if (routineCaller(state.getViewCaller())) {
                routineRemoveExerciseController.execute(state.getRoutineName(), state.getRoutineExerciseName());
            }
        } catch (RuntimeException exception) {
            errorLabel.setText("Unable to delete exercise. Please try again.");
            errorLabel.setVisible(true);
            Logger.getLogger(ExerciseAccessView.class.getName()).log(Level.WARNING, "Exercise deletion failed", exception);
        } finally {
            deleting = false;
            updateButtons();
            revalidate(); repaint();
        }
    }

    private static boolean present(String text) { return text != null && !text.isBlank(); }

    private void updateButtons() {
        ExerciseAccessState state = viewModel.getState();
        boolean workoutCaller = WorkoutDraftView.VIEW_NAME.equals(state.getViewCaller());
        boolean routineCaller = routineCaller(state.getViewCaller());
        boolean canDeleteWorkout = workoutCaller && state.getExercise() != null
                && state.getExerciseIndex() >= 0 && workoutDraftDeleteExerciseController != null;
        boolean canDeleteRoutine = routineCaller && present(state.getRoutineName())
                && present(state.getRoutineExerciseName()) && routineRemoveExerciseController != null;
        backButton.setEnabled(!deleting && supportedCaller(state.getViewCaller()));
        deleteButton.setEnabled(!deleting && (canDeleteWorkout || canDeleteRoutine));
        deleteButton.setToolTipText(routineCaller ? "Delete this exercise from the routine" : "Delete this exercise from the current workout");
    }

    @Override
    public void stateChanged() {
        ExerciseData exercise = viewModel.getState().getExercise();
        heading.setText(exercise == null ? Objects.toString(viewModel.getState().getRoutineExerciseName(), "Exercise") : Objects.toString(exercise.getName(), "Exercise"));
        setsValue.setText(exercise == null ? "—" : ExerciseDisplay.sets(exercise));
        repsOrDistanceValue.setText(exercise == null ? "—" : ExerciseDisplay.repsOrDistance(exercise));
        weightOrTimeValue.setText(exercise == null ? "—" : ExerciseDisplay.weightOrTime(exercise));
        errorLabel.setVisible(false);
        updateButtons();
        revalidate();
        repaint();
    }
}
