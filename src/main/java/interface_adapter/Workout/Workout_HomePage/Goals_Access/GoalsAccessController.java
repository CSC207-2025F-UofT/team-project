package interface_adapter.Workout.Workout_HomePage.Goals_Access;

import use_case.goal.get.GetGoalsInputBoundary;

public class GoalsAccessController {

    private final GetGoalsInputBoundary getGoalsInteractor;

    public GoalsAccessController(GetGoalsInputBoundary getGoalsInteractor) {
        this.getGoalsInteractor = getGoalsInteractor;
    }

    public void execute() {
        getGoalsInteractor.execute();
    }
}
