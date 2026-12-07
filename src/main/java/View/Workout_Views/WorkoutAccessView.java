package View.Workout_Views;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.Workout_Submit.WorkoutAccessViewModel;
import interface_adapter.Workout.Workout_Submit.WorkoutAccessViewModelListener;
import use_case.log_workout.ExerciseData;
import use_case.log_workout.WorkoutData;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class WorkoutAccessView extends JPanel implements WorkoutAccessViewModelListener {

    public static final String VIEW_NAME = "workout access";

    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);

    private final MasterViewManager masterViewManager;
    private final WorkoutAccessViewModel workoutAccessViewModel;
    private final JLabel heading = new JLabel();
    private final JLabel completionHeading = new JLabel("Workout Complete!", SwingConstants.CENTER);
    private final JLabel exerciseCount = new JLabel();
    private final JButton backButton = new JButton("\u2190 Back");
    private final JPanel exerciseContainer = new JPanel();

    public WorkoutAccessView(MasterViewManager masterViewManager,  WorkoutAccessViewModel workoutAccessViewModel) {
        this.masterViewManager = masterViewManager;
        this.workoutAccessViewModel = workoutAccessViewModel;

        setLayout(new BorderLayout());
        add(buildMainContent(), BorderLayout.CENTER);
        workoutAccessViewModel.addListener(this);
        stateChanged();
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(PAGE_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        heading.setText("Workout");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        // Stack the navigation row above the routine title.
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);

        JPanel navigationRow = new JPanel(new BorderLayout());
        navigationRow.setOpaque(false);
        backButton.setForeground(ACCENT);
        backButton.setContentAreaFilled(false);
        backButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backButton.setToolTipText("Back to Workout Homepage");
        backButton.addActionListener(event -> {
            masterViewManager.setState("workout homepage");
            masterViewManager.notifyViewChanged();
        });
        navigationRow.add(backButton, BorderLayout.WEST);

        header.add(navigationRow, BorderLayout.NORTH);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        completionHeading.setFont(completionHeading.getFont().deriveFont(Font.BOLD, 26f));
        completionHeading.setForeground(ACCENT);
        completionHeading.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel details = new JPanel(new BorderLayout(0, 5));
        details.setOpaque(false);
        exerciseCount.setForeground(new Color(100, 100, 100));
        details.add(heading, BorderLayout.NORTH);
        details.add(exerciseCount, BorderLayout.SOUTH);
        details.setAlignmentX(Component.CENTER_ALIGNMENT);
        titles.add(completionHeading);
        titles.add(Box.createVerticalStrut(16));
        titles.add(details);
        header.add(titles, BorderLayout.CENTER);
        content.add(header, BorderLayout.NORTH);

        exerciseContainer.setLayout(new BoxLayout(exerciseContainer, BoxLayout.Y_AXIS));
        exerciseContainer.setBackground(PAGE_BACKGROUND);
        JScrollPane scrollPane = new JScrollPane(exerciseContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        content.add(scrollPane, BorderLayout.CENTER);
        return content;
    }

    /** Render display names from exercise-list presenter/view model. */
    public void renderExercises(java.util.List<ExerciseData> exercises) {
        exerciseContainer.removeAll();
        if (exercises.isEmpty()) {
            JLabel empty = new JLabel("No exercises recorded.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            exerciseContainer.add(empty);
        }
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

    @Override
    public void stateChanged() {
        WorkoutData workout = workoutAccessViewModel.getState().getWorkoutData();
        if (workout == null) {
            heading.setText("Workout");
            completionHeading.setVisible(false);
            exerciseCount.setText("No completed workout to display.");
            renderExercises(List.of());
            return;
        }
        completionHeading.setVisible(true);
        String name = workout.getName();
        heading.setText(name == null || name.isBlank() ? "Workout" : name);
        List<ExerciseData> exercises = workout.getExercises();
        if (exercises == null) exercises = List.of();
        int count = exercises.size();
        exerciseCount.setText(count + (count == 1 ? " exercise" : " exercises"));
        renderExercises(exercises);
    }
}
