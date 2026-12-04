package interface_adapter.saved_queries;

import entity.EphemerisData;
import interface_adapter.ViewManagerModel;
import use_case.saved_queries.SavedQueriesOutputBoundary;
import use_case.saved_queries.SavedQueriesOutputData;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Converts saved observations into information that can be displayed
 * in the saved queries view.
 */
public class SavedQueriesPresenter implements SavedQueriesOutputBoundary {
    private final SavedQueriesViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    /**
     * Creates a SavedQueriesPresenter with the given view models.
     * @param viewModel The view model of the saved queries view.
     * @param viewManagerModel The model used to switch between views.
     */
    public SavedQueriesPresenter(SavedQueriesViewModel viewModel,
                                 ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    /**
     * Presents the list of saved observations and opens the saved queries view.
     * @param data The output data containing the saved observations.
     */
    @Override
    public void presentList(SavedQueriesOutputData data) {
        updateState(data);
        viewManagerModel.setState(SavedQueriesViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Presents the details of the selected observation.
     * @param data The output data containing the selected observation index.
     */
    @Override
    public void presentSelection(SavedQueriesOutputData data) {
        updateState(data);
    }

    /**
     * Displays an error when saved observations cannot be retrieved.
     * @param message The error message to be displayed.
     */
    @Override
    public void presentError(String message) {
        viewModel.setState(new SavedQueriesState(
                Collections.emptyList(), -1, "", message));

        viewManagerModel.setState(SavedQueriesViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Updates the state with the summaries, selected observation,
     * and message to be displayed.
     * @param data The output data of the saved queries use case.
     */
    private void updateState(SavedQueriesOutputData data) {
        List<String> summaries = new ArrayList<>();

        for (EphemerisData result : data.getResults()) {
            summaries.add(result.getName() + " | "
                    + Instant.ofEpochSecond(result.getTime()));
        }

        int index = data.getSelectedIndex();

        String details = index < 0
                ? "" : createDetails(data.getResults().get(index));

        String message = summaries.isEmpty()
                ? "You have no saved queries."
                : "Select a saved query to view its details.";

        viewModel.setState(new SavedQueriesState(
                summaries, index, details, message));
    }

    /**
     * Creates a formatted description of a saved observation.
     * @param data The observation to be displayed.
     * @return The name, time, observation location, azimuth and altitude.
     */
    private String createDetails(EphemerisData data) {
        List<Float> location = data.getObservationLocation();
        List<Float> position = data.getObservedObjectLocation();

        return "Object: " + data.getName()
                + "\nTime (UTC): " + Instant.ofEpochSecond(data.getTime())
                + "\nLongitude: " + location.get(0)
                + "\nLatitude: " + location.get(1)
                + "\nAzimuth: " + position.get(0) + "°"
                + "\nAltitude: " + position.get(1) + "°";
    }
}
