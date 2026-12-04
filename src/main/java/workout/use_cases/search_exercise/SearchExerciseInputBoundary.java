package workout.use_cases.search_exercise;

/**
 * Input Boundary for the Search Exercise Use Case.
 */
public interface SearchExerciseInputBoundary {

    /**
     * Executes the Search Exercise Use Case.
     *
     * @param inputData the input data containing the search query
     */
    void execute(SearchExerciseInputData inputData);
}