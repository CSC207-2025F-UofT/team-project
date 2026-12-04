package workout.use_cases.search_exercise;

import workout.data_access.ExerciseSearchDataAccessInterface;
import workout.entities.Exercise;

import java.util.List;

/**
 * Handles searching for exercises by name.
 */
public class SearchExerciseInteractor implements SearchExerciseInputBoundary {

    private final ExerciseSearchDataAccessInterface exerciseSearchDataAccess;
    private final SearchExerciseOutputBoundary exercisePresenter;

    /**
     * Creates a SearchExerciseInteractor with its required dependencies.
     *
     * @param exerciseSearchDataAccess the data access object used to search exercises
     * @param exercisePresenter the presenter that prepares the search results view
     */
    public SearchExerciseInteractor(
            ExerciseSearchDataAccessInterface exerciseSearchDataAccess,
            SearchExerciseOutputBoundary exercisePresenter) {

        if (exerciseSearchDataAccess == null) {
            throw new IllegalArgumentException("Exercise search data access cannot be null.");
        }

        if (exercisePresenter == null) {
            throw new IllegalArgumentException("Exercise presenter cannot be null.");
        }

        this.exerciseSearchDataAccess = exerciseSearchDataAccess;
        this.exercisePresenter = exercisePresenter;
    }

    /**
     * Searches for exercises whose names partially match the user's query.
     *
     * @param inputData the input data containing the search query
     */
    @Override
    public void execute(SearchExerciseInputData inputData) {

        if (inputData == null) {
            exercisePresenter.prepareFailView("Search input cannot be null.");
            return;
        }

        String query = inputData.getQuery();

        if (query == null || query.trim().isEmpty()) {
            exercisePresenter.prepareFailView("Please enter an exercise name.");
            return;
        }

        List<Exercise> matchingExercises =
                exerciseSearchDataAccess.searchExercises(query.trim());

        if (matchingExercises == null) {
            exercisePresenter.prepareFailView("Unable to search for exercises.");
            return;
        }

        exercisePresenter.prepareSuccessView(
                new SearchExerciseOutputData(matchingExercises)
        );
    }
}