package use_case.food_bank.search_food;

import entity.FoodItem;

import java.util.List;

/**
 * Data access interface for the Search Food use case.
 *
 * <p>Defines the repository operations required to search
 * foods stored in the user's personal food bank.
 *
 * <p>The interface retrieves available food entries without
 * performing name matching. Filtering is handled by the
 * Search Food interactor to keep business logic independent
 * of the underlying storage implementation.
 *
 * <p>Implementations may use in-memory storage, JSON files,
 * or another persistence mechanism.
 */
public interface SearchFoodDataAccessInterface {

    /**
     * Retrieves all food items stored in the food bank.
     *
     * <p>The returned list is used by the Search Food
     * interactor to perform case-insensitive partial-name
     * matching.
     *
     * @return a list of stored food items, or an empty list
     *         if the food bank contains no foods
     */
    List<FoodItem> getAllFoods();
}
