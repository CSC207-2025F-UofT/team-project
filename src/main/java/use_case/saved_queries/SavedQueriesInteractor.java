package use_case.saved_queries;

import entity.EphemerisData;

import java.io.UncheckedIOException;
import java.util.List;

/**
 * Retrieves and selects saved observations of the current user.
 */
public class SavedQueriesInteractor implements SavedQueriesInputBoundary {
    private final SavedQueriesDataAccessInterface dataAccess;
    private final SavedQueriesOutputBoundary presenter;

    /**
     * Creates a SavedQueriesInteractor.
     * @param dataAccess The data access interface for saved queries.
     * @param presenter The output boundary of the use case.
     */
    public SavedQueriesInteractor(
            SavedQueriesDataAccessInterface dataAccess,
            SavedQueriesOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Retrieves the current user's saved observations.
     */
    @Override
    public void execute() {
        load(-1);
    }

    /**
     * Selects a saved observation.
     * @param index The index of the selected observation.
     */
    @Override
    public void select(int index) {
        load(index);
    }

    /**
     * Retrieves and presents the saved observations.
     * @param index The selected index, or -1 for no selection.
     */
    private void load(int index) {
        final List<EphemerisData> results;

        try {
            String username = dataAccess.getCurrentUsername();
            results = dataAccess.getSavedQueries(username);
        }
        catch (IllegalStateException | UncheckedIOException ex) {
            presenter.presentError("Could not load saved queries.");
            return;
        }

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
