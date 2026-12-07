package interface_adapter.Workout.Workout_HomePage;


import use_case.goal.get.GetGoalsInputBoundary;

/**
 * Controller for the routines access use case.
 */
public class WorkoutHomepageController {

    private final GetGoalsInputBoundary getGoalsInteractor;

    public WorkoutHomepageController(GetGoalsInputBoundary getGoalsInteractor) {
        this.getGoalsInteractor = getGoalsInteractor;
    }
    /**
     * Executes the Get Routines Use Case.
     */
    public void execute() {
        getGoalsInteractor.execute();
    }

}
