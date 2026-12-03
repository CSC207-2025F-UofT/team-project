package use_case.workout_history;

import java.util.*;

public class WorkoutHistoryOutputData {
    private final List<WorkoutEntry> history;
    private final ActivityTuple activityToModify;
    public static final String ACTIVITY_TYPE_WORKOUT = "workout";
    public static final String ACTIVITY_TYPE_EXERCISE = "exercise";

    private WorkoutHistoryOutputData(List<WorkoutEntry> history, ActivityTuple activityToModify) {
        this.history = List.copyOf(history);
        this.activityToModify = activityToModify;
    }

    /**
     * output of requestHistory()
     */
    public static WorkoutHistoryOutputData ofHistory(List<WorkoutEntry> history) {
        return new WorkoutHistoryOutputData(Objects.requireNonNull(history, "history"), null);
    }

    /**
     * output of modifyHistory()
     */
    public static WorkoutHistoryOutputData ofActivityToModify(ActivityTuple activityToModify) {
        return new WorkoutHistoryOutputData(List.of(),
                Objects.requireNonNull(activityToModify, "activityToModify"));
    }

    public List<WorkoutEntry> getHistory() { return history; }
    public Optional<ActivityTuple> getActivityToModify() { return Optional.ofNullable(activityToModify); }

    @Override
    public String toString() {
        return "WorkoutHistoryOutputData{history=" + history + ", activityToModify=" + activityToModify + '}';
    }
}
