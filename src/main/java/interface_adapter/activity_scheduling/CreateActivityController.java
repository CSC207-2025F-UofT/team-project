package interface_adapter.activity_scheduling;

import use_case.activity_scheduling.CreateActivityInputBoundary;
import use_case.activity_scheduling.CreateActivityInputData;

import java.time.LocalDate;
import java.time.LocalTime;

public class CreateActivityController {

    private final CreateActivityInputBoundary interactor;

    public CreateActivityController(
            CreateActivityInputBoundary interactor) {

        this.interactor = interactor;
    }

    public void execute(
            String userId,
            String tripId,
            String name,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String location,
            String description) {

        CreateActivityInputData inputData =
                new CreateActivityInputData(
                        userId,
                        tripId,
                        name,
                        date,
                        startTime,
                        endTime,
                        location,
                        description
                );

        interactor.execute(inputData);
    }
}
