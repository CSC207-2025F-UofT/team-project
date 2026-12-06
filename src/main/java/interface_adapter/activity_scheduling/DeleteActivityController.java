package interface_adapter.activity_scheduling;

import use_case.activity_scheduling.DeleteActivityInputBoundary;
import use_case.activity_scheduling.DeleteActivityInputData;

public class DeleteActivityController {

    private final DeleteActivityInputBoundary interactor;

    public DeleteActivityController(
            DeleteActivityInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String userId, String activityId) {
        interactor.execute(
                new DeleteActivityInputData(
                        userId, activityId));
    }
}
