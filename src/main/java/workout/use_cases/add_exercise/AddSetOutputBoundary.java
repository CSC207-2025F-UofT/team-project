package workout.use_cases.add_exercise;

/**
 * Defines the output boundary for adding a set to a workout exercise.
 */
public interface AddSetOutputBoundary {

    /**
     * Prepares the success view after a set has been added.
     *
     * @param outputData the output data containing the updated workout draft
     */
    void prepareSuccessView(AddSetOutputData outputData);

    /**
     * Prepares the failure view when a set cannot be added.
     *
     * @param errorMessage the explanation of why adding the set failed
     */
    void prepareFailView(String errorMessage);
}