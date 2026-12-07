package interface_adapter.Workout.Workout_Draft_Add_Exercise;

import use_case.log_workout.add_exercise.AddExerciseInputBoundary;
import use_case.log_workout.add_exercise.AddExerciseInputData;

import java.time.LocalDateTime;

/**
 * Controller for the Add Exercise use case.
 */
public class WorkoutDraftAddExerciseController {

    private final AddExerciseInputBoundary addExerciseInteractor;

    /**
     * Creates an AddExerciseController with its required interactor.
     *
     * @param addExerciseInteractor the interactor that adds the exercise
     */
    public WorkoutDraftAddExerciseController(AddExerciseInputBoundary addExerciseInteractor) {
        this.addExerciseInteractor = addExerciseInteractor;
    }

    /**
     * Adds the selected exercise to the current workout draft.
     *
     * @param exerciseName the name of the selected exercise
     */
    public void execute(String exerciseName, int sets, double repsOrDistance, double weightOrTime) {

        AddExerciseInputData inputData = new AddExerciseInputData(exerciseName,
                LocalDateTime.now(),
                sets,
                repsOrDistance,
                weightOrTime);
        addExerciseInteractor.execute(inputData);
    }
}
