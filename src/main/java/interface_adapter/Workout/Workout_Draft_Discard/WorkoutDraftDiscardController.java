package interface_adapter.Workout.Workout_Draft_Discard;

import use_case.log_workout.discard_workout.DiscardWorkoutDraftInputBoundary;
import use_case.log_workout.discard_workout.DiscardWorkoutDraftInputData;

public class WorkoutDraftDiscardController {

    private final DiscardWorkoutDraftInputBoundary discardWorkoutDraftInteractor;

    public WorkoutDraftDiscardController(DiscardWorkoutDraftInputBoundary discardWorkoutDraftInteractor) {
        this.discardWorkoutDraftInteractor = discardWorkoutDraftInteractor;
    }

    public void execute() {
        DiscardWorkoutDraftInputData discardWorkoutDraftInputData = new DiscardWorkoutDraftInputData();
        discardWorkoutDraftInteractor.execute(discardWorkoutDraftInputData);
    }
}
