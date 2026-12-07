package use_case.exercise.search_exercise;

/**
 * The Input Data for the Search Exercise Use Case.
 */
public class SearchExerciseInputData {

    private final String query;

    private final String viewCaller;

    /**
     * Creates SearchExerciseInputData with the user's search query.
     *
     * @param query the exercise name or partial name entered by the user
     */
    public SearchExerciseInputData(String query, String viewCaller) {
        this.query = query;
        this.viewCaller = viewCaller;
    }

    /**
     * Returns the user's search query.
     *
     * @return the exercise search query
     */
    public String getQuery() {
        return query;
    }

    public String getViewCaller() {
        return viewCaller;
    }
}
