package interface_adapter.search_food;

import use_case.search_food.SearchFoodOutputBoundary;
import use_case.search_food.SearchFoodOutputData;

import java.util.List;

/**
 * Presenter for the Search Food use case.
 *
 * <p>Receives search results from the Search Food interactor
 * through the output boundary and updates the corresponding
 * view model.
 *
 * <p>The view model notifies registered listeners whenever
 * its search results change, allowing the Food Bank view
 * to update the displayed table.
 *
 * <p>The presenter does not directly access Swing components,
 * domain repositories, or concrete data access implementations.
 *
 * <p>This class follows Clean Architecture by separating
 * the use case's output processing from the user interface.
 */
public class SearchFoodPresenter implements SearchFoodOutputBoundary {

    /** View model updated by this presenter. */
    private final SearchFoodViewModel viewModel;

    /**
     * Constructs the Search Food presenter.
     *
     * @param viewModel view model receiving search results
     * @throws IllegalArgumentException if viewModel is null
     */
    public SearchFoodPresenter(SearchFoodViewModel viewModel) {
        if (viewModel == null) {
            throw new IllegalArgumentException(
                    "Search Food view model cannot be null.");
        }

        this.viewModel = viewModel;
    }

    /**
     * Prepares the view model after a successful search.
     *
     * <p>Transfers the matching food entries and the result
     * message provided by the interactor to the view model.
     *
     * <p>A search returning no matching foods is still
     * considered successful and produces an empty list.
     *
     * @param outputData output containing matching foods
     *                   and a result message
     * @throws IllegalArgumentException if outputData is null
     */
    @Override
    public void prepareSuccessView(SearchFoodOutputData outputData) {
        if (outputData == null) {
            throw new IllegalArgumentException(
                    "Search Food output data cannot be null.");
        }

        List<SearchFoodOutputData.FoodData> foods =
                outputData.getFoods();

        viewModel.setSuccessResult(
                foods,
                outputData.getMessage());
    }

    /**
     * Prepares the view model after an unsuccessful search.
     *
     * <p>Clears previous search results and forwards the
     * failure message to the view model.
     *
     * <p>The view model notifies its listeners so the
     * Food Bank table can display the error state.
     *
     * @param errorMessage description of the search failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setFailureResult(errorMessage);
    }
}
