package use_case.log_workout;

import java.time.LocalDateTime;

public class WorkoutDraftData {

    private final WorkoutData workout;
    private final boolean isNewWorkout;
    private final LocalDateTime originalDateTime;

    public WorkoutDraftData(
            WorkoutData workout,
            boolean isNewWorkout,
            LocalDateTime originalDateTime) {
        this.workout = workout;
        this.isNewWorkout = isNewWorkout;
        this.originalDateTime = originalDateTime;
    }

    public WorkoutData getWorkout() {
        return workout;
    }

    public boolean isNewWorkout() {
        return isNewWorkout;
    }

    public LocalDateTime getOriginalDateTime() {
        return originalDateTime;
    }
}