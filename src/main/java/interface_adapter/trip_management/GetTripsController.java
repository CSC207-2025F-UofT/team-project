package interface_adapter.trip_management;

import use_case.trip_management.GetTripsInputBoundary;

public class GetTripsController {

    private final GetTripsInputBoundary interactor;

    public GetTripsController(GetTripsInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String userId) {
        interactor.execute(userId);
    }
}
