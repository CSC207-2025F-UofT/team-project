package use_case.look_up_place_name;

import java.util.Optional;

// The Look Up Place Name Interactor: asks the place name service what is at a position.
public class LookUpPlaceNameInteractor implements LookUpPlaceNameInputBoundary {

    private final PlaceNameDataAccessInterface placeNameDataAccess;
    private final LookUpPlaceNameOutputBoundary presenter;

    public LookUpPlaceNameInteractor(PlaceNameDataAccessInterface placeNameDataAccess,
                                     LookUpPlaceNameOutputBoundary presenter) {
        this.placeNameDataAccess = placeNameDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(LookUpPlaceNameInputData inputData) {
        final double latitude = inputData.getLatitude();
        final double longitude = inputData.getLongitude();
        final Optional<String> placeName = placeNameDataAccess.findPlaceName(latitude, longitude);

        if (placeName.isPresent()) {
            presenter.prepareSuccessView(new LookUpPlaceNameOutputData(latitude, longitude, placeName.get()));
        }
        else {
            presenter.prepareFailView(latitude, longitude);
        }
    }
}
