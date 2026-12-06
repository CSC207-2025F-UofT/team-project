package interface_adapter.Workout.Workout_Draft_Delete_Exercise;

import use_case.log_workout.remove_exercise.RemoveExerciseInputBoundary;
import use_case.log_workout.remove_exercise.RemoveExerciseInputData;

public class WorkoutDraftDeleteExerciseController {

    private final RemoveExerciseInputBoundary removeExerciseInteractor;

    public WorkoutDraftDeleteExerciseController(RemoveExerciseInputBoundary removeExerciseInteractor) {
        this.removeExerciseInteractor = removeExerciseInteractor;
    }

    public void execute(int exerciseIndex) {
        final RemoveExerciseInputData inputData = new RemoveExerciseInputData(exerciseIndex);
        removeExerciseInteractor.execute(inputData);
    }
}
