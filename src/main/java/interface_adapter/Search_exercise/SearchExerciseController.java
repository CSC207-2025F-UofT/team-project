package interface_adapter.Search_exercise;

import use_case.exercise.search_exercise.SearchExerciseInputBoundary;
import use_case.exercise.search_exercise.SearchExerciseInputData;

/**
 * Controller for the Search Exercise use case.
 */
public class SearchExerciseController {

    private final SearchExerciseInputBoundary searchExerciseInteractor;

    /**
     * Creates a SearchExerciseController with its required interactor.
     *
     * @param searchExerciseInteractor the interactor that performs the search
     */
    public SearchExerciseController(
            SearchExerciseInputBoundary searchExerciseInteractor) {
        this.searchExerciseInteractor = searchExerciseInteractor;
    }

    /**
     * Executes an exercise search using the user's query.
     *
     * @param query the exercise name or partial name to search for
     */
    public void execute(String query, String viewCaller) {
        SearchExerciseInputData inputData = new SearchExerciseInputData(query,  viewCaller);
        searchExerciseInteractor.execute(inputData);
    }
}