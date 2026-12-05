package use_case.workout_history;

import java.util.*;

public class WorkoutHistoryOutputData {
    private final List<WorkoutEntry> history;

    /**
     * output the matching workouts, already filtered and sorted.
     */
    public WorkoutHistoryOutputData(List<WorkoutEntry> history) {
        this.history = List.copyOf(Objects.requireNonNull(history, "history"));
    }

    public List<WorkoutEntry> getHistory() { return history; }

    @Override
    public String toString() {
        return "WorkoutHistoryOutputData{history=" + history + '}';
    }
}

