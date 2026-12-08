package interface_adapter.route_planner;

import use_case.look_up_place_name.LookUpPlaceNameInputBoundary;
import use_case.look_up_place_name.LookUpPlaceNameInputData;

// The Controller for the Look Up Place Name Use Case.
public class LookUpPlaceNameController {

    private final LookUpPlaceNameInputBoundary lookUpPlaceNameInteractor;

    public LookUpPlaceNameController(LookUpPlaceNameInputBoundary lookUpPlaceNameInteractor) {
        this.lookUpPlaceNameInteractor = lookUpPlaceNameInteractor;
    }

    // Looks up the place name at a position; slow (network), so call it off the Swing thread.
    public void execute(double latitude, double longitude) {
        lookUpPlaceNameInteractor.execute(new LookUpPlaceNameInputData(latitude, longitude));
    }
}
