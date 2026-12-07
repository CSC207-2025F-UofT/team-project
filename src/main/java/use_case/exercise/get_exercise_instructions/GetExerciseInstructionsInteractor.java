package use_case.exercise.get_exercise_instructions;

import data_access.SearchExerciseDataAccessInterface;

import java.util.List;

public class GetExerciseInstructionsInteractor implements GetExerciseInstructionsInputBoundary{

    private final SearchExerciseDataAccessInterface exerciseSearchDataAccess;
    private final GetExerciseInstructionsOutputBoundary exerciseInstructionsPresenter;

    public GetExerciseInstructionsInteractor(
            SearchExerciseDataAccessInterface searchExerciseDataAccessInterface,
            GetExerciseInstructionsOutputBoundary getExerciseInstructionsOutputBoundary) {

        if (searchExerciseDataAccessInterface == null || getExerciseInstructionsOutputBoundary == null) {
            throw new IllegalArgumentException("Arguments cannot be null.");
        }

        this.exerciseSearchDataAccess = searchExerciseDataAccessInterface;
        this.exerciseInstructionsPresenter = getExerciseInstructionsOutputBoundary;
    }

    @Override
    public void execute(GetExerciseInstructionsInputData inputData) {

        if (inputData == null) {
            exerciseInstructionsPresenter.prepareFailView("Search input cannot be null.");
            return;
        }

        String query = inputData.getExerciseName();

        if (query == null || query.trim().isEmpty()) {
            exerciseInstructionsPresenter.prepareFailView("Please enter an exercise name.");
            return;
        }

        List<String> exerciseInstructions =
                exerciseSearchDataAccess.searchExerciseInstructions(query.trim());

        if (exerciseInstructions == null) {
            exerciseInstructionsPresenter.prepareFailView("Unable to search for exercises.");
            return;
        }

        String completeInstructions = String.join(" ", exerciseInstructions);
        exerciseInstructionsPresenter.prepareSuccessView(
                new GetExerciseInstructionsOutputData(completeInstructions, inputData.getRequestId()));
    }
}
