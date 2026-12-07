package View.Workout_History_Views;

import interface_adapter.MasterViewManager;
import use_case.workout_history.ExerciseEntry;
import use_case.workout_history.WorkoutEntry;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;

/** Read-only workout detail card. All exercises come from the selected WorkoutEntry. */
public final class WorkoutHistoryWorkoutAccessView extends JPanel {
    public static final String VIEW_NAME = "workout history workout access";
    private final MasterViewManager manager;
    private final WorkoutHistoryWorkoutExerciseAccessView exerciseAccessView;
    private final JLabel heading = HistoryViewSupport.heading("Workout");
    private final JLabel subtitle = HistoryViewSupport.secondary(" ");
    private final JPanel exerciseContainer = HistoryViewSupport.listPanel();
    private final JScrollPane exerciseScroll = HistoryViewSupport.scroll(exerciseContainer);

    public WorkoutHistoryWorkoutAccessView(MasterViewManager manager,
                                           WorkoutHistoryWorkoutExerciseAccessView exerciseAccessView) {
        this.manager = Objects.requireNonNull(manager);
        this.exerciseAccessView = Objects.requireNonNull(exerciseAccessView);
        setLayout(new BorderLayout());
        JPanel page = HistoryViewSupport.page();
        page.add(HistoryViewSupport.header(heading, subtitle, manager,
                WorkoutHistoryView.VIEW_NAME), BorderLayout.NORTH);
        page.add(exerciseScroll, BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);
        renderExercises(List.of());
    }

    public void setWorkout(WorkoutEntry workout) {
        Objects.requireNonNull(workout);
        heading.setText(workout.getName());
        subtitle.setText(HistoryViewSupport.date(workout.getDate()) + "  \u00b7  "
                + HistoryViewSupport.count(workout.getExercises().size()));
        renderExercises(workout.getExercises());
        exerciseScroll.getVerticalScrollBar().setValue(0);
    }

    public void renderExercises(List<ExerciseEntry> exercises) {
        exerciseContainer.removeAll();
        if (exercises == null || exercises.isEmpty()) {
            HistoryViewSupport.empty(exerciseContainer, "No exercises recorded.");
        } else {
            for (ExerciseEntry exercise : exercises) {
                JButton card = HistoryViewSupport.card(exercise.getName(),
                        "Sets: " + exercise.getSets(),
                        "Reps / Distance: " + HistoryViewSupport.repsOrDistance(exercise),
                        "Weight / Time: " + HistoryViewSupport.weightOrTime(exercise));
                card.addActionListener(event -> {
                    exerciseAccessView.setExercise(exercise);
                    HistoryViewSupport.navigate(manager, WorkoutHistoryWorkoutExerciseAccessView.VIEW_NAME);
                });
                HistoryViewSupport.addCard(exerciseContainer, card);
            }
        }
        exerciseContainer.revalidate();
        exerciseContainer.repaint();
    }
}

