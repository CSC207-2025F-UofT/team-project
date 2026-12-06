package interface_adapter.trip_management;

import use_case.trip_management.UpdateTripInputBoundary;
import use_case.trip_management.UpdateTripInputData;

import java.time.LocalDate;

public class UpdateTripController {

    private final UpdateTripInputBoundary interactor;

    public UpdateTripController(
            UpdateTripInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(
            String tripId,
            String userId,
            String destination,
            LocalDate startDate,
            LocalDate endDate) {

        UpdateTripInputData inputData =
                new UpdateTripInputData(
                        tripId,
                        userId,
                        destination,
                        startDate,
                        endDate
                );

        interactor.execute(inputData);
    }
}
