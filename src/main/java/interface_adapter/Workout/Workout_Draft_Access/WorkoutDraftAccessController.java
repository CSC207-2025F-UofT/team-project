package interface_adapter.Workout.Workout_Draft_Access;

import use_case.log_workout.get_workout.GetWorkoutInputBoundary;

public class WorkoutDraftAccessController {

    private final GetWorkoutInputBoundary getWorkoutInteractor;

    public WorkoutDraftAccessController(GetWorkoutInputBoundary getWorkoutInteractor) {
        this.getWorkoutInteractor = getWorkoutInteractor;
    }

    public void execute() {
        getWorkoutInteractor.execute();
    }
}
