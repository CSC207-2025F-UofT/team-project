package interface_adapter.Workout.Workout_HomePage.Goal_Access;

import use_case.goal.get_single.GetGoalInputBoundary;
import use_case.goal.get_single.GetGoalInputData;

public class GoalAccessController {


    private final GetGoalInputBoundary getGoalInteractor;

    public GoalAccessController(GetGoalInputBoundary getGoalInteractor) {
        this.getGoalInteractor = getGoalInteractor;
    }

    public void execute(String goalID) {
        final GetGoalInputData inputData = new GetGoalInputData(goalID);
        getGoalInteractor.execute(inputData);
    }
}
