package interface_adapter.trip_management;

import java.time.LocalDate;

import use_case.trip_management.CreateTripInputBoundary;
import use_case.trip_management.CreateTripInputData;

public class CreateTripController {

    private final CreateTripInputBoundary interactor;

    public CreateTripController(
            CreateTripInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(
            String userId,
            String destination,
            LocalDate startDate,
            LocalDate endDate) {

        CreateTripInputData inputData =
                new CreateTripInputData(
                        userId,
                        destination,
                        startDate,
                        endDate
                );

        interactor.execute(inputData);
    }
}
