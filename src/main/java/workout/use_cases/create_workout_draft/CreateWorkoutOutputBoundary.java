package workout.use_cases.create_workout_draft;

/**
 * Output Boundary for the Create Workout Use Case.
 */
public interface CreateWorkoutOutputBoundary {

    /**
     * Prepares the success view for the Create Workout Use Case.
     *
     * @param outputData the output data
     */
    void prepareSuccessView(CreateWorkoutOutputData outputData);

    /**
     * Prepares the failure view for the Create Workout Use Case.
     *
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}