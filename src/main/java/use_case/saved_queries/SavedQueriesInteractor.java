package use_case.saved_queries;

import entity.EphemerisData;

import java.io.UncheckedIOException;
import java.util.ArrayList;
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

        // Convert entities into the values needed by the presenter.
        List<SavedQueriesOutputData.ObservationData> observations = new ArrayList<>();
        for (EphemerisData result : results) {
            List<Float> location = result.getObservationLocation();
            List<Float> position = result.getObservedObjectLocation();
            observations.add(new SavedQueriesOutputData.ObservationData(
                    result.getName(), result.getTime(),
                    location.get(0), location.get(1),
                    position.get(0), position.get(1)));
        }

        if (index >= 0 && index < observations.size()) {
            presenter.presentSelection(
                    new SavedQueriesOutputData(observations, index));
        }
        else {
            presenter.presentList(
                    new SavedQueriesOutputData(observations, -1));
        }
    }
}
