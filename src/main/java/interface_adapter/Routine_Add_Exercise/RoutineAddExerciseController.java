package interface_adapter.Routine_Add_Exercise;

import use_case.routine.add_exercise.RoutineAddExerciseInputBoundary;
import use_case.routine.add_exercise.RoutineAddExerciseInputData;

/**
 * Controller for the routine add exercise use case.
 */
public class RoutineAddExerciseController {

    private final RoutineAddExerciseInputBoundary routineAddExerciseInteractor;

    public RoutineAddExerciseController(RoutineAddExerciseInputBoundary routineAddExerciseInteractor) {
        this.routineAddExerciseInteractor = routineAddExerciseInteractor;
    }

    /**
     * Adds an exercise to a specified routine given that the exercise is valid
     * @param routineName, routine to add exercise to
     * @param exerciseName, exercise to add
     */
    public void execute(String routineName, String exerciseName) {
        final RoutineAddExerciseInputData routineAddExerciseInputData = new RoutineAddExerciseInputData(routineName, exerciseName);

        routineAddExerciseInteractor.execute(routineAddExerciseInputData);
    }
}
