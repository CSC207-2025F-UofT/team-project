package use_case.log_workout.search_exercise;

/**
 * The Input Data for the Search Exercise Use Case.
 */
public class SearchExerciseInputData {

    private final String query;

    /**
     * Creates SearchExerciseInputData with the user's search query.
     *
     * @param query the exercise name or partial name entered by the user
     */
    public SearchExerciseInputData(String query) {
        this.query = query;
    }

    /**
     * Returns the user's search query.
     *
     * @return the exercise search query
     */
    String getQuery() {
        return query;
    }
}
