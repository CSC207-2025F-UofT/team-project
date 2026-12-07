package use_case.workout_history;

/**
 * Input data for the workout history use case.
 */
public class WorkoutHistoryInputData {
    private final String searchParameter;
    private final boolean filterParameter;

    /**
     * Creates a new {@code WorkoutHistoryInputData}.
     *
     * @param searchParameter the search text to filter workouts; {@code null} is treated as empty
     * @param filterParameter {@code true} to sort in ascending date order; {@code false} or
     *     {@code null} for descending
     */
    public WorkoutHistoryInputData(String searchParameter, Boolean filterParameter) {
        this.searchParameter = searchParameter == null ? "" : searchParameter.trim();
        this.filterParameter = Boolean.TRUE.equals(filterParameter);
    }

    /**
     * Returns the trimmed search text.
     *
     * @return the trimmed search text, never {@code null} (may be empty)
     */
    public String getSearchParameter() {
        return searchParameter;
    }

    /**
     * Returns whether results should be sorted in ascending date order.
     *
     * @return {@code true} if results should be in ascending date order,
     *     {@code false} for descending
     */
    public boolean getFilterParameter() {
        return filterParameter;
    }

    @Override
    public String toString() {
        return "WorkoutHistoryInputData{searchParameter='" + searchParameter
                + "', filterParameter=" + filterParameter + '}';
    }
}
