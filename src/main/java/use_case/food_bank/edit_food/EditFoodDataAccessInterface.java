package use_case.food_bank.edit_food;

import entity.FoodItem;

/**
 * Defines the data access operations required by the Edit Food use case.
 *
 * <p>This interface belongs to the use-case layer and provides an
 * abstraction over the food repository. The Edit Food interactor
 * depends on this interface instead of a concrete data access
 * implementation, following the Dependency Inversion Principle.</p>
 *
 * <p>Implementations are responsible for retrieving existing foods,
 * checking name uniqueness, and persisting updated food information.</p>
 *
 * <p>Editing an existing food must preserve its unique identifier.
 * Existing planned and recorded food portions should retain their
 * previously stored nutritional snapshots.</p>
 */
public interface EditFoodDataAccessInterface {

    /**
     * Retrieves an existing food by its unique identifier.
     *
     * @param foodId the unique identifier of the food
     * @return the matching FoodItem, or null if no food exists
     *         with the specified identifier
     */
    FoodItem getFoodById(String foodId);

    /**
     * Checks whether another food already uses the specified name.
     *
     * <p>The comparison must be case-insensitive. The food identified
     * by excludedFoodId must not be considered a duplicate, allowing
     * users to edit a food without changing its name.</p>
     *
     * @param name the proposed food name
     * @param excludedFoodId the identifier of the food being edited
     * @return true if another food already uses the name;
     *         false otherwise
     */
    boolean existsByNameExcludingId(
            String name, String excludedFoodId);

    /**
     * Persists changes to an existing food.
     *
     * <p>The supplied FoodItem must have the same identifier as
     * the food being updated. This operation must replace the
     * existing food rather than create a new database entry.</p>
     *
     * @param updatedFood the updated food information
     * @throws IllegalArgumentException if the food is null,
     *         does not exist, or violates repository constraints
     */
    void updateFood(FoodItem updatedFood);
}
