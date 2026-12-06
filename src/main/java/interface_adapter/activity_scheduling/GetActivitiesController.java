package interface_adapter.activity_scheduling;

import use_case.activity_scheduling.GetActivitiesInputBoundary;
import use_case.activity_scheduling.GetActivitiesInputData;

public class GetActivitiesController {

    private final GetActivitiesInputBoundary interactor;

    public GetActivitiesController(
            GetActivitiesInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String userId, String tripId) {

        interactor.execute(
                new GetActivitiesInputData(userId, tripId));
    }
}
