package workout.entities;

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

    /**
     * Returns the working workout.
     *
     * @return the workout being created or edited
     */
    public Workout getWorkout() {
        return workout;
    }

    /**
     * Returns whether this draft represents a new workout.
     *
     * @return true if this is a new workout, false if it is an edit
     */
    public boolean isNewWorkout() {
        return isNewWorkout;
    }

    /**
     * Returns the original workout's date and time.
     *
     * @return the original date and time, or null for a new workout
     */
    public LocalDateTime getOriginalDateTime() {
        return originalDateTime;
    }
}