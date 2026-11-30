package interface_adapter.saved_queries;

import use_case.saved_queries.SavedQueriesInputBoundary;

/**
 * Handles user actions in the saved queries use case.
 */
public class SavedQueriesController {
    private final SavedQueriesInputBoundary interactor;

    /**
     * Creates a SavedQueriesController with the given interactor.
     * @param interactor The input boundary of the saved queries use case.
     */
    public SavedQueriesController(
            SavedQueriesInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Executes the use case to retrieve the user's saved observations.
     */
    public void execute() {
        interactor.execute();
    }

    /**
     * Selects a saved observation at the given index.
     * @param index The index of the selected observation.
     */
    public void select(int index) {
        interactor.select(index);
    }
}