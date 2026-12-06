package interface_adapter.food_bank.search_food;

import use_case.food_bank.search_food.SearchFoodOutputBoundary;
import use_case.food_bank.search_food.SearchFoodOutputData;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Presenter for the Search Food use case.
 *
 * <p>Receives search results from the Search Food interactor
 * through the output boundary and converts them into
 * presentation-ready data.</p>
 *
 * <p>The presenter updates the Search Food view model,
 * which notifies registered listeners when search
 * results change.</p>
 *
 * <p>This class does not directly access Swing components,
 * domain entities, repositories, or concrete data
 * access implementations.</p>
 *
 * <p>By converting use-case output DTOs into presentation
 * DTOs, the presenter keeps the ViewModel independent
 * of use-case-specific data structures.</p>
 */
public class SearchFoodPresenter implements SearchFoodOutputBoundary {

    /** View model receiving presentation-ready search results. */
    private final SearchFoodViewModel viewModel;

    /**
     * Constructs the Search Food presenter.
     *
     * @param viewModel view model receiving search results
     * @throws IllegalArgumentException if the view model is null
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
     * <p>Converts each use-case food DTO into a
     * presentation-specific food DTO.</p>
     *
     * <p>A search returning no matching foods is still
     * considered successful and produces an empty list.</p>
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

        List<SearchFoodViewModel.FoodData> foods =
                outputData.getFoods().stream()
                        .map(this::toPresentationData)
                        .collect(Collectors.toList());

        viewModel.setSuccessResult(
                foods,
                outputData.getMessage());
    }

    /**
     * Prepares the view model after an unsuccessful search.
     *
     * <p>Clears previous results and forwards the failure
     * message to the view model.</p>
     *
     * @param errorMessage description of the search failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setFailureResult(errorMessage);
    }

    /**
     * Converts a use-case food DTO into presentation data.
     *
     * <p>Preserves the food identifier, name, and nutritional
     * values per 100 grams.</p>
     *
     * <p>This conversion separates the use-case representation
     * from the data representation consumed by the Swing view.</p>
     *
     * @param food use-case food search result
     * @return presentation-ready food information
     */
    private SearchFoodViewModel.FoodData toPresentationData(
            SearchFoodOutputData.FoodData food) {

        return new SearchFoodViewModel.FoodData(
                food.getId(),
                food.getName(),
                food.getCalories(),
                food.getProtein(),
                food.getCarbs(),
                food.getFat());
    }
}