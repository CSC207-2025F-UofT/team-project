package use_case.log_workout.add_exercise;


/**
 * Output Boundary for the Add Exercise Use Case.
 */
public interface AddExerciseOutputBoundary {

    /**
     * Prepares the success view after an exercise is added.
     *
     * @param outputData the output data containing the updated workout draft
     */
    void prepareSuccessView(AddExerciseOutputData outputData);

    /**
     * Prepares the failure view when an exercise cannot be added.
     *
     * @param errorMessage the explanation of why the operation failed
     */
    void prepareFailView(String errorMessage);
}