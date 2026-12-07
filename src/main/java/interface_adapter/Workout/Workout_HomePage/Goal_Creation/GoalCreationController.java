package interface_adapter.Workout.Workout_HomePage.Goal_Creation;

import entity.GoalType;
import use_case.goal.create.CreateGoalInputBoundary;
import use_case.goal.create.CreateGoalInputData;

public class GoalCreationController {

    private final CreateGoalInputBoundary createGoalInteractor;

    public GoalCreationController(CreateGoalInputBoundary createGoalInteractor) {
        this.createGoalInteractor = createGoalInteractor;
    }

    public void execute(String exerciseName, GoalType goalType, double targetRepsOrDistance, double targetWeightOrTime){
        final CreateGoalInputData inputData = new  CreateGoalInputData(exerciseName, goalType, targetRepsOrDistance, targetWeightOrTime);
        createGoalInteractor.execute(inputData);
    }
}
