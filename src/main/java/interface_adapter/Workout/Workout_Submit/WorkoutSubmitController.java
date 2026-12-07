package interface_adapter.Workout.Workout_Submit;

import use_case.log_workout.submit_workout.SubmitWorkoutDraftInputBoundary;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftInputData;

public class WorkoutSubmitController {

    private final SubmitWorkoutDraftInputBoundary submitWorkoutDraftInteractor;

    public WorkoutSubmitController(SubmitWorkoutDraftInputBoundary submitWorkoutDraftInteractor) {
        this.submitWorkoutDraftInteractor = submitWorkoutDraftInteractor;
    }

    public void execute() {
        submitWorkoutDraftInteractor.execute(new SubmitWorkoutDraftInputData());
    }
}
