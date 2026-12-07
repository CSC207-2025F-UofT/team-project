package View.Workout_History_Views;

import interface_adapter.MasterViewManager;
import use_case.workout_history.ExerciseEntry;
import javax.swing.*;
import java.awt.*;
import java.util.Objects;

/** Read-only summary of one exercise in a historical workout. */
public final class WorkoutHistoryWorkoutExerciseAccessView extends JPanel {
    public static final String VIEW_NAME = "workout history workout exercise access";
    private final JLabel heading = HistoryViewSupport.heading("Exercise");
    private final JLabel loggedAt = HistoryViewSupport.secondary(" ");
    private final JLabel sets = new JLabel("\u2014");
    private final JLabel repsOrDistance = new JLabel("\u2014");
    private final JLabel weightOrTime = new JLabel("\u2014");

    public WorkoutHistoryWorkoutExerciseAccessView(MasterViewManager manager) {
        Objects.requireNonNull(manager);
        setLayout(new BorderLayout());
        JPanel page = HistoryViewSupport.page();
        page.add(HistoryViewSupport.header(heading, loggedAt, manager,
                WorkoutHistoryWorkoutAccessView.VIEW_NAME), BorderLayout.NORTH);
        JPanel details = HistoryViewSupport.detailCard();
        details.add(HistoryViewSupport.detailRow("Sets", sets));
        details.add(HistoryViewSupport.detailRow("Reps / Distance", repsOrDistance));
        details.add(HistoryViewSupport.detailRow("Weight / Time", weightOrTime));
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(details, BorderLayout.NORTH);
        page.add(body, BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);
    }

    /** Update the existing page using the immutable entry already retrieved. */
    public void setExercise(ExerciseEntry exercise) {
        Objects.requireNonNull(exercise);
        heading.setText(exercise.getName());
        loggedAt.setText("Logged: " + HistoryViewSupport.date(exercise.getDate()));
        sets.setText(Integer.toString(exercise.getSets()));
        repsOrDistance.setText(HistoryViewSupport.repsOrDistance(exercise));
        weightOrTime.setText(HistoryViewSupport.weightOrTime(exercise));
        revalidate();
        repaint();
    }
}

