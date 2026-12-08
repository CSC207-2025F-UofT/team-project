package use_case.food_bank.search_food;

import entity.FoodItem;
import entity.NutritionTotals;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Interactor for the Search Food use case.
 *
 * <p>Retrieves food items from the personal food bank and
 * filters them using case-insensitive partial-name matching.
 *
 * <p>Leading and trailing whitespace in the search query
 * is ignored. An empty query returns all stored foods.
 *
 * <p>Matching foods are sorted alphabetically by name
 * before being passed to the output boundary.
 *
 * <p>This interactor depends only on use-case boundaries
 * and domain entities. It does not depend on Swing,
 * controllers, presenters, or concrete data access classes.
 */
public class SearchFoodInteractor implements SearchFoodInputBoundary {

    /** Data access interface for retrieving stored foods. */
    private final SearchFoodDataAccessInterface dataAccess;

    /** Output boundary for presenting search results. */
    private final SearchFoodOutputBoundary presenter;

    /**
     * Constructs the Search Food interactor.
     *
     * @param dataAccess interface for retrieving stored foods
     * @param presenter output boundary for search results
     * @throws IllegalArgumentException if a dependency is null
     */
    public SearchFoodInteractor(
            SearchFoodDataAccessInterface dataAccess,
            SearchFoodOutputBoundary presenter) {

        if (dataAccess == null || presenter == null) {
            throw new IllegalArgumentException(
                    "Search Food dependencies cannot be null.");
        }

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Executes the Search Food use case.
     *
     * <p>Normalizes the search query, retrieves available
     * foods, and selects those whose names contain the query.
     *
     * <p>An empty query matches all foods. A query with
     * no matches produces a successful empty result.
     *
     * @param inputData input containing the search query
     * @throws IllegalArgumentException if inputData is null
     */
    @Override
    public void execute(SearchFoodInputData inputData) {
        if (inputData == null) {
            throw new IllegalArgumentException(
                    "Search input data cannot be null.");
        }

        String normalizedQuery = normalize(inputData.getQuery());

        final List<FoodItem> allFoods;

        try {
            allFoods = dataAccess.getAllFoods();

            if (allFoods == null) {
                throw new IllegalStateException(
                        "Food repository returned null.");
            }
        }
        catch (RuntimeException exception) {
            presenter.prepareFailView(
                    "Unable to search the food bank.");
            return;
        }

        List<FoodItem> matchingFoods = new ArrayList<>();

        for (FoodItem food : allFoods) {
            if (normalize(food.getName()).contains(normalizedQuery)) {
                matchingFoods.add(food);
            }
        }

        matchingFoods.sort(
                Comparator.comparing(
                        food -> normalize(food.getName())));

        List<SearchFoodOutputData.FoodData> results =
                new ArrayList<>();

        for (FoodItem food : matchingFoods) {
            NutritionTotals nutrition = food.getNutritionPer100g();

            SearchFoodOutputData.FoodData foodData =
                    new SearchFoodOutputData.FoodData(
                            food.getId(),
                            food.getName(),
                            nutrition.getCalories(),
                            nutrition.getProtein(),
                            nutrition.getCarbs(),
                            nutrition.getFat());

            results.add(foodData);
        }

        String message = createResultMessage(
                normalizedQuery, results.size());

        SearchFoodOutputData outputData =
                new SearchFoodOutputData(results, message);

        presenter.prepareSuccessView(outputData);
    }

    /**
     * Normalizes a string for case-insensitive matching.
     *
     * <p>Removes leading and trailing whitespace and uses
     * locale-independent lowercase conversion.
     *
     * @param value string to normalize
     * @return normalized string
     */
    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Creates a message describing the search results.
     *
     * @param query normalized search query
     * @param count number of matching foods
     * @return user-facing result message
     */
    private String createResultMessage(String query, int count) {
        if (query.isEmpty()) {
            return count == 1
                    ? "1 food in the food bank."
                    : count + " foods in the food bank.";
        }

        if (count == 0) {
            return "No matching foods found.";
        }

        return count == 1
                ? "1 matching food found."
                : count + " matching foods found.";
    }
}
