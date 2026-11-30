package use_case.saved_queries;

/**
 * Defines how the saved queries use case presents its results.
 */
public interface SavedQueriesOutputBoundary {

    /**
     * Presents the list of saved observations.
     * @param data The saved observations and selection state.
     */
    void presentList(SavedQueriesOutputData data);

    /**
     * Presents the details of the selected observation.
     * @param data The saved observations and selected index.
     */
    void presentSelection(SavedQueriesOutputData data);
}