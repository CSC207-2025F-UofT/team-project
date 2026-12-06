package interface_adapter.Workout.Workout_Create_New;

import use_case.log_workout.create_workout.CreateWorkoutInputBoundary;
import use_case.log_workout.create_workout.CreateWorkoutInputData;

import java.time.LocalDateTime;

public class WorkoutCreateNewController {

    private final CreateWorkoutInputBoundary createWorkoutInteractor;

    public WorkoutCreateNewController(CreateWorkoutInputBoundary createWorkoutInteractor) {
        this.createWorkoutInteractor = createWorkoutInteractor;
    }

    public void execute() {
        final CreateWorkoutInputData inputData = new CreateWorkoutInputData(LocalDateTime.now());
        createWorkoutInteractor.execute(inputData);
    }
}
