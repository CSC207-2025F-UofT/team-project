package interface_adapter.Workout.Workout_HomePage.Goal_Complete;

import use_case.goal.complete.CompleteGoalInputBoundary;
import use_case.goal.complete.CompleteGoalInputData;

public class GoalCompleteController {

    private final CompleteGoalInputBoundary completeGoalInteractor;

    public GoalCompleteController(CompleteGoalInputBoundary completeGoalInteractor) {
        this.completeGoalInteractor = completeGoalInteractor;
    }

    public void execute(String goalID) {
        final CompleteGoalInputData inputData = new CompleteGoalInputData(goalID);
        completeGoalInteractor.execute(inputData);
    }
}
