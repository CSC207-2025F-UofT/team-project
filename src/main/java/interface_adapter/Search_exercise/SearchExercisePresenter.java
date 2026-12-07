package interface_adapter.Search_exercise;

import use_case.exercise.search_exercise.SearchExerciseOutputBoundary;
import use_case.exercise.search_exercise.SearchExerciseOutputData;

/**
 * Presents the results of the Search Exercise use case.
 */
public class SearchExercisePresenter implements SearchExerciseOutputBoundary {

    SearchExerciseViewModel viewModel;
    /**
     * Creates a SearchExercisePresenter with its required ViewModel.
     *
     * @param viewModel the ViewModel for the search bar.
     */
    public SearchExercisePresenter(SearchExerciseViewModel viewModel) {
        this.viewModel = viewModel;
    }

    /**
     * Updates the view with the matching exercise names.
     *
     * @param outputData the output data containing the matching exercises
     */
    @Override
    public void prepareSuccessView(SearchExerciseOutputData outputData) {
        final SearchExerciseState state = viewModel.getState();
        state.setExerciseSearchResults(outputData.getExercises());
        state.setViewCaller(outputData.getViewCaller());
        viewModel.notifyStateChanged();
    }

    /**
     * Updates the view with an error message.
     *
     * @param errorMessage the error message to display
     */
    @Override
    public void prepareFailView(String errorMessage) {
        /**
         * Prepare fail view simply does nothing in either case of:
         *  Case input is null: then search returns nothing.
         *  Case input cannot be found: then search also returns nothing.
         *  Note: The job of deciding whether an exercise search input can be used
         *        to create an exercise is determined by the corresponding AddExercise usecase.
         *        The search bar itself does not know what is and isn't a valid exercise name,
         *        it only knows whether or not the API returns something for the inputted
         *        exercise name.
         */
    }
}
