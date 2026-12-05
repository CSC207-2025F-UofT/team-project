package interface_adapter.Log_Workout;

import entity.Exercise;
import use_case.log_workout.add_exercise.AddExerciseInputBoundary;
import use_case.log_workout.add_exercise.AddExerciseInputData;

import java.time.LocalDateTime;

/**
 * Controller for the Add Exercise use case.
 */
public class AddExerciseController {

    private final AddExerciseInputBoundary addExerciseInteractor;

    /**
     * Creates an AddExerciseController with its required interactor.
     *
     * @param addExerciseInteractor the interactor that adds the exercise
     */
    public AddExerciseController(AddExerciseInputBoundary addExerciseInteractor) {
        this.addExerciseInteractor = addExerciseInteractor;
    }

    /**
     * Adds the selected exercise to the current workout draft.
     *
     * @param exerciseName the name of the selected exercise
     */
    public void execute(String exerciseName) {
        Exercise exercise = new Exercise(
                exerciseName,
                LocalDateTime.now(),
                0,
                0,
                0
        );

        AddExerciseInputData inputData = new AddExerciseInputData(exercise);
        addExerciseInteractor.execute(inputData);
    }
}
