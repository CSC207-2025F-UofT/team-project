package use_case.workout_history;

public class WorkoutHistoryInputData {
    private final String searchParameter;
    private final boolean filterParameter;

    public WorkoutHistoryInputData(String searchParameter, Boolean filterParameter) {
        this.searchParameter = searchParameter == null ? "" : searchParameter.trim();
        this.filterParameter = Boolean.TRUE.equals(filterParameter);
    }

    /** @return the trimmed search text, never {@code null} (may be empty) */
    public String getSearchParameter() {
        return searchParameter;
    }

    /** @return {@code true} if results should be in ascending date order, {@code false} for descending */
    public boolean getFilterParameter() {
        return filterParameter;
    }

    @Override
    public String toString() {
        return "WorkoutHistoryInputData{searchParameter='" + searchParameter
                + "', filterParameter=" + filterParameter + '}';
    }
}
