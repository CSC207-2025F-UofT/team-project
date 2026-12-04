package use_case.food_bank.import_food;

import java.util.List;

/**
 * Output data for the Import Food use case.
 *
 * <p>Encapsulates the foods returned by an external
 * nutritional database after a successful search.</p>
 *
 * <p>Each food contains an external identifier, name,
 * and nutritional information normalized per 100 grams.</p>
 *
 * <p>This class does not contain Swing components,
 * HTTP responses, or provider-specific JSON structures.</p>
 *
 * <p>The returned list is immutable to prevent callers
 * from modifying the search results after construction.</p>
 */
public final class ImportFoodOutputData {

    /** Foods matching the user's search query. */
    private final List<ExternalFoodSearchResult> foods;

    /**
     * Constructs output data containing matching foods.
     *
     * <p>An empty list represents a successful search
     * that found no matching foods.</p>
     *
     * @param foods matching external foods
     * @throws NullPointerException if foods or any
     *         element in the list is null
     */
    public ImportFoodOutputData(
            List<ExternalFoodSearchResult> foods) {

        this.foods = List.copyOf(foods);
    }

    /**
     * Returns the matching external foods.
     *
     * @return immutable list of matching foods
     */
    public List<ExternalFoodSearchResult> getFoods() {
        return foods;
    }
}