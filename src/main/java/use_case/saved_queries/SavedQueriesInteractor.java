package use_case.saved_queries;

import entity.EphemerisData;
import java.util.List;

/**
 * Retrieves the saved observations of the current user
 * and handles the selection of a saved observation.
 */
public class SavedQueriesInteractor implements SavedQueriesInputBoundary {
    private final SavedQueriesDataAccessInterface dataAccess;
    private final SavedQueriesOutputBoundary presenter;

    /**
     * Creates a SavedQueriesInteractor with the given data access and presenter.
     * @param dataAccess The data access interface for saved queries.
     * @param presenter The output boundary for presenting saved queries.
     */
    public SavedQueriesInteractor(
            SavedQueriesDataAccessInterface dataAccess,
            SavedQueriesOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Retrieves the current user's saved observations
     * and presents them without selecting an observation.
     */
    @Override
    public void execute() {
        String username = dataAccess.getCurrentUsername();

        List<EphemerisData> results =
                dataAccess.getSavedQueries(username);

        presenter.presentList(
                new SavedQueriesOutputData(results, -1));
    }

    /**
     * Selects a saved observation at the given index.
     * Presents the list without a selection if the index is invalid.
     * @param index The index of the selected observation.
     */
    @Override
    public void select(int index) {
        String username = dataAccess.getCurrentUsername();

        List<EphemerisData> results =
                dataAccess.getSavedQueries(username);

        if (index >= 0 && index < results.size()) {
            presenter.presentSelection(
                    new SavedQueriesOutputData(results, index));
        }
        else {
            presenter.presentList(
                    new SavedQueriesOutputData(results, -1));
        }
    }
}