package interface_adapter.Search_Exercise_Instructions;

import use_case.exercise.get_exercise_instructions.GetExerciseInstructionsInputBoundary;
import use_case.exercise.get_exercise_instructions.GetExerciseInstructionsInputData;

public class SearchExerciseInstructionsController {

    private final GetExerciseInstructionsInputBoundary getExerciseInstructionsInteractor;

    public SearchExerciseInstructionsController(GetExerciseInstructionsInputBoundary getExerciseInstructionsInteractor) {
        this.getExerciseInstructionsInteractor = getExerciseInstructionsInteractor;
    }

    public void execute(String exerciseName) {
        execute(exerciseName, null);
    }

    public void execute(String exerciseName, String requestId) {
        getExerciseInstructionsInteractor.execute(
                new GetExerciseInstructionsInputData(exerciseName, requestId));
    }
}