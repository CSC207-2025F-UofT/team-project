package interface_adapter.Search_exercise;

import interface_adapter.Workout.WorkoutDraftViewModel;
import use_case.log_workout.search_exercise.SearchExerciseOutputBoundary;
import use_case.log_workout.search_exercise.SearchExerciseOutputData;

/**
 * Presents the results of the Search Exercise use case.
 */
public class SearchExercisePresenter implements SearchExerciseOutputBoundary {

    private final WorkoutDraftViewModel workoutDraftViewModel;

    /**
     * Creates a SearchExercisePresenter with its required ViewModel.
     *
     * @param workoutDraftViewModel the ViewModel for the workout draft view
     */
    public SearchExercisePresenter(WorkoutDraftViewModel workoutDraftViewModel) {
        this.workoutDraftViewModel = workoutDraftViewModel;
    }

    /**
     * Updates the view with the matching exercise names.
     *
     * @param outputData the output data containing the matching exercises
     */
    @Override
    public void prepareSuccessView(SearchExerciseOutputData outputData) {
        //workoutDraftViewModel.setExerciseSearchResults(outputData.getExercises());
        //workoutDraftViewModel.setErrorMessage(null);
        workoutDraftViewModel.notifyStateChanged();
    }

    /**
     * Updates the view with an error message.
     *
     * @param errorMessage the error message to display
     */
    @Override
    public void prepareFailView(String errorMessage) {
        //workoutDraftViewModel.setErrorMessage(errorMessage);
        workoutDraftViewModel.notifyStateChanged();
    }
}
