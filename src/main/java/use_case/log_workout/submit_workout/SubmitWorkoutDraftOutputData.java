package use_case.log_workout.submit_workout;

import entity.Workout;
import use_case.log_workout.WorkoutData;

/**
 * Holds the output data produced after successfully submitting a workout draft.
 */
public class SubmitWorkoutDraftOutputData {

    private final WorkoutData workoutData;

    /**
     * Constructs output data containing the submitted workout.
     *
     * @param workoutData the workout that was submitted
     */
    public SubmitWorkoutDraftOutputData(WorkoutData workoutData) {
        this.workoutData = workoutData;
    }

    /**
     * Returns the submitted workout.
     *
     * @return the submitted workout
     */
    public WorkoutData getWorkoutData() {
        return workoutData;
    }
}
