package use_case.journal;

import entity.Location;

import java.io.IOException;

/**
 * Use Case 2: finds the place the user typed and draws it on a map.
 * The place is saved with the entry when the user clicks Save (WriteJournalEntryInteractor).
 */
public class SearchLocationInteractor
        implements SearchLocationInputBoundary {

    private final MapGateway mapGateway;
    private final SearchLocationOutputBoundary presenter;

    public SearchLocationInteractor(
            MapGateway mapGateway,
            SearchLocationOutputBoundary presenter) {

        this.mapGateway = mapGateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(SearchLocationInputData inputData) {

        String query = inputData.getQuery() == null
                ? ""
                : inputData.getQuery().trim();

        if (query.isEmpty()) {
            presenter.prepareFailView("Type a place to search for.");
            return;
        }

        Location place;

        try {
            place = mapGateway.findPlace(query);
        } catch (IOException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        if (place == null) {
            presenter.prepareFailView("Could not find " + query + ".");
            return;
        }

        // The place is still useful without a picture, so a failed map only drops the preview.
        byte[] mapImage;

        try {
            mapImage = mapGateway.getMapImage(place);
        } catch (IOException e) {
            mapImage = null;
        }

        presenter.prepareSuccessView(new SearchLocationOutputData(
                place.getName(),
                place.getLatitude(),
                place.getLongitude(),
                mapImage));
    }
}
