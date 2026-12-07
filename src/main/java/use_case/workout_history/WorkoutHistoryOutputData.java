package use_case.workout_history;

import java.util.List;
import java.util.Objects;

/**
 * Output data for the workout history use case.
 */
public class WorkoutHistoryOutputData {
    private final List<WorkoutEntry> history;

    /**
     * Creates a new {@code WorkoutHistoryOutputData}.
     *
     * @param history the matching workouts, already filtered and sorted
     */
    public WorkoutHistoryOutputData(List<WorkoutEntry> history) {
        this.history = List.copyOf(Objects.requireNonNull(history, "history"));
    }

    public List<WorkoutEntry> getHistory() {
        return history;
    }

    @Override
    public String toString() {
        return "WorkoutHistoryOutputData{history=" + history + '}';
    }
}

