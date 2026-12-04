package use_case.log_workout.search_exercise;

/**
 * Output Boundary for the Search Exercise Use Case.
 */
public interface SearchExerciseOutputBoundary {

    /**
     * Prepares the view with the matching exercise suggestions.
     *
     * @param outputData the output data containing the matching exercises
     */
    void prepareSuccessView(SearchExerciseOutputData outputData);

    /**
     * Prepares the view with an error message.
     *
     * @param errorMessage the error message to display
     */
    void prepareFailView(String errorMessage);
}
