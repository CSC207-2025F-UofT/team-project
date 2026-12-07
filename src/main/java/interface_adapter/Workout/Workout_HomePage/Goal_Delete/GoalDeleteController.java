package interface_adapter.Workout.Workout_HomePage.Goal_Delete;

import use_case.goal.delete.DeleteGoalInputBoundary;
import use_case.goal.delete.DeleteGoalInputData;

public class GoalDeleteController {

    private final DeleteGoalInputBoundary deleteGoalInteractor;
    public GoalDeleteController(DeleteGoalInputBoundary interactor) {
        this.deleteGoalInteractor = interactor;
    }

    public void execute(String goalID) {
        deleteGoalInteractor.execute(new DeleteGoalInputData(goalID));
    }
}
