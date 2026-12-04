package workout.use_cases.remove_exercise;

/**
 * Defines the output boundary for removing a set from a workout exercise.
 */
public interface RemoveSetOutputBoundary {

    /**
     * Prepares the success view after a set has been removed.
     *
     * @param outputData the output data containing the updated workout draft
     */
    void prepareSuccessView(RemoveSetOutputData outputData);

    /**
     * Prepares the failure view when a set cannot be removed.
     *
     * @param errorMessage the explanation of why removing the set failed
     */
    void prepareFailView(String errorMessage);
}
