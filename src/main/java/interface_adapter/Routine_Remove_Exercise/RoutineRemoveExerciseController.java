package interface_adapter.Routine_Remove_Exercise;

import use_case.routine.remove_exercise.RoutineRemoveExerciseInputBoundary;
import use_case.routine.remove_exercise.RoutineRemoveExerciseInputData;

public class RoutineRemoveExerciseController {

    private final RoutineRemoveExerciseInputBoundary routineRemoveExerciseInteractor;

    public RoutineRemoveExerciseController(RoutineRemoveExerciseInputBoundary routineRemoveExerciseInteractor) {
        this.routineRemoveExerciseInteractor = routineRemoveExerciseInteractor;
    }

    public void execute(String routineName, String exerciseName) {
        routineRemoveExerciseInteractor.execute(new RoutineRemoveExerciseInputData(routineName, exerciseName));
    }
}
