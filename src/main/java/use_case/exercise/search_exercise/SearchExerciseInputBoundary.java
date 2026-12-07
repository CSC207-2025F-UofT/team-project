package use_case.exercise.search_exercise;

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