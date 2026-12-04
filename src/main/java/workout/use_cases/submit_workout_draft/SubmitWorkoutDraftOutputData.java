package workout.use_cases.submit_workout_draft;

import workout.entities.Workout;

/**
 * Holds the output data produced after successfully submitting a workout draft.
 */
public class SubmitWorkoutDraftOutputData {

    private final Workout workout;

    /**
     * Constructs output data containing the submitted workout.
     *
     * @param workout the workout that was submitted
     */
    public SubmitWorkoutDraftOutputData(Workout workout) {
        this.workout = workout;
    }

    /**
     * Returns the submitted workout.
     *
     * @return the submitted workout
     */
    public Workout getWorkout() {
        return workout;
    }
}
