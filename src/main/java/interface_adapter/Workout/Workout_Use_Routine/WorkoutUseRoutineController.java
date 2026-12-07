package interface_adapter.Workout.Workout_Use_Routine;

import use_case.log_workout.use_routine.UseRoutineInputBoundary;
import use_case.log_workout.use_routine.UseRoutineInputData;

public class WorkoutUseRoutineController {

    private final UseRoutineInputBoundary useRoutineInteractor;

    public WorkoutUseRoutineController(UseRoutineInputBoundary useRoutineInteractor) {
        this.useRoutineInteractor = useRoutineInteractor;
    }

    public void execute(String routineId, boolean changeWorkoutName) {
        UseRoutineInputData inputData =
                new UseRoutineInputData(routineId, changeWorkoutName);
        useRoutineInteractor.execute(inputData);
    }
}
