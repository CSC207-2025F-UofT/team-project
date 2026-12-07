package interface_adapter.Workout.Workout_Draft_Delete_Exercise;

import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseInputBoundary;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseInputData;

public class WorkoutDraftDeleteExerciseController {

    private final WorkoutRemoveExerciseInputBoundary removeExerciseInteractor;

    public WorkoutDraftDeleteExerciseController(WorkoutRemoveExerciseInputBoundary removeExerciseInteractor) {
        this.removeExerciseInteractor = removeExerciseInteractor;
    }

    public void execute(int exerciseIndex) {
        final WorkoutRemoveExerciseInputData inputData = new WorkoutRemoveExerciseInputData(exerciseIndex);
        removeExerciseInteractor.execute(inputData);
    }
}
