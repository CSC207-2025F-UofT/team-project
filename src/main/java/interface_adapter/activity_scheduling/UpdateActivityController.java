package interface_adapter.activity_scheduling;

import use_case.activity_scheduling.UpdateActivityInputBoundary;
import use_case.activity_scheduling.UpdateActivityInputData;

import java.time.LocalDate;
import java.time.LocalTime;

public class UpdateActivityController {

    private final UpdateActivityInputBoundary interactor;

    public UpdateActivityController(
            UpdateActivityInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(
            String userId,
            String activityId,
            String name,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            String location,
            String description) {

        interactor.execute(new UpdateActivityInputData(
                userId,
                activityId,
                name,
                date,
                startTime,
                endTime,
                location,
                description
        ));
    }
}
