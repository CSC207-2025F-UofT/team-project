package entity;

import java.time.LocalDateTime;

/**
 * Represents an unfinished workout or an unfinished edit of a saved workout.
 */
public class WorkoutDraft {

    private final Workout workout;
    private final boolean isNewWorkout;
    private final LocalDateTime originalDateTime;

    /**
     * Creates a WorkoutDraft.
     *
     * @param workout the working workout being created or edited
     * @param isNewWorkout whether this is a brand-new workout
     * @param originalDateTime the date and time of the original saved workout,
     *                         or null if this is a new workout
     */
    public WorkoutDraft(Workout workout, boolean isNewWorkout,
                        LocalDateTime originalDateTime) {

        if (workout == null) {
            throw new IllegalArgumentException("Workout cannot be null.");
        }

        if (isNewWorkout && originalDateTime != null) {
            throw new IllegalArgumentException(
                    "A new workout cannot have an original date and time.");
        }

        if (!isNewWorkout && originalDateTime == null) {
            throw new IllegalArgumentException(
                    "An edit draft must have an original date and time.");
        }

        this.workout = workout;
        this.isNewWorkout = isNewWorkout;
        this.originalDateTime = originalDateTime;
    }

    public Workout getWorkout() {
        return workout;
    }

    public boolean isNewWorkout() {
        return isNewWorkout;
    }

    public LocalDateTime getOriginalDateTime() {
        return originalDateTime;
    }
}
