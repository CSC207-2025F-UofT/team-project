package interface_adapter.find_restaurants;

import java.util.ArrayList;
import java.util.List;
import use_case.find_restaurants.FindRestaurantsOutputBoundary;
import use_case.find_restaurants.FindRestaurantsOutputData;

/** Presenter for the Find Restaurants use case. */
public class FindRestaurantsPresenter implements FindRestaurantsOutputBoundary {
    private final FindRestaurantsViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the Find Restaurants view model
     */
    public FindRestaurantsPresenter(FindRestaurantsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(FindRestaurantsOutputData outputData) {
        List<String> lines = new ArrayList<>();
        for (FindRestaurantsOutputData.RestaurantResult r : outputData.results()) {
            lines.add(
                    String.format(
                            "%s - %.1f km - %s - %s",
                            r.name(),
                            r.distanceKm(),
                            String.join(", ", r.matchingTags()),
                            r.address()));
        }
        FindRestaurantsState state = viewModel.getState();
        state.setMatchedLocation(outputData.matchedLocation());
        state.setResultLines(lines);
        state.setErrorMessage(lines.isEmpty() ? "No restaurants found nearby." : "");
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        FindRestaurantsState state = viewModel.getState();
        state.setResultLines(new ArrayList<>());
        state.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
