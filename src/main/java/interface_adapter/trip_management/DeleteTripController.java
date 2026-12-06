package interface_adapter.trip_management;

import use_case.trip_management.DeleteTripInputBoundary;
import use_case.trip_management.DeleteTripInputData;

public class DeleteTripController {

    private final DeleteTripInputBoundary interactor;

    public DeleteTripController(
            DeleteTripInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String tripId, String userId) {
        DeleteTripInputData inputData =
                new DeleteTripInputData(tripId, userId);

        interactor.execute(inputData);
    }
}
