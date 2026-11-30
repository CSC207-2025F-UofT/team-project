package use_case.saved_queries;

/**
 * Defines the actions available in the saved queries use case.
 */
public interface SavedQueriesInputBoundary {

    /**
     * Retrieves and presents the current user's saved observations.
     */
    void execute();

    /**
     * Selects a saved observation.
     * @param index The index of the selected observation.
     */
    void select(int index);
}