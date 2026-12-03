package use_case.search_location;

import entity.Location;

import java.io.IOException;

/**
 * Finds the place a traveller typed for a journal entry and draws it on a map. Saving the place with the entry
 * is done by the Write Journal Entry use case when the user clicks Save.
 */
public class SearchLocationInteractor implements SearchLocationInputBoundary {
    private final MapService mapService;
    private final SearchLocationOutputBoundary presenter;

    /**
     * Creates the interactor.
     * @param mapService what looks up places and draws maps
     * @param presenter what shows the result
     */
    public SearchLocationInteractor(MapService mapService, SearchLocationOutputBoundary presenter) {
        this.mapService = mapService;
        this.presenter = presenter;
    }

    @Override
    public void execute(SearchLocationInputData inputData) {
        String query = inputData.getQuery() == null ? "" : inputData.getQuery().trim();
        if (query.isEmpty()) {
            presenter.prepareFailView("Type a place to search for.");
            return;
        }
        if (!mapService.isAvailable()) {
            presenter.prepareFailView("Location search is unavailable: no Geoapify API key is set.");
            return;
        }

        Location place;
        try {
            place = mapService.findPlace(query);
        }
        catch (IOException e) {
            presenter.prepareFailView("Could not reach the map service.");
            return;
        }
        if (place == null) {
            presenter.prepareFailView("Could not find " + query + ".");
            return;
        }

        // The place is still useful without a picture, so a failed map only drops the preview.
        byte[] mapImage;
        try {
            mapImage = mapService.getMapImage(place);
        }
        catch (IOException e) {
            mapImage = null;
        }

        presenter.prepareSuccessView(new SearchLocationOutputData(
                place.getName(), place.getLatitude(), place.getLongitude(), mapImage));
    }
}
