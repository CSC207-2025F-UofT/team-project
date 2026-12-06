package use_case.food_bank.delete_food;

import entity.FoodItem;

/**
 * Defines the data access operations required by the
 * Delete Food use case.
 *
 * <p>This interface belongs to the use-case layer and
 * provides an abstraction over the food repository.
 * The Delete Food interactor depends on this interface
 * rather than a concrete data access implementation,
 * following the Dependency Inversion Principle.</p>
 *
 * <p>Implementations are responsible for retrieving
 * existing foods and permanently removing selected
 * foods from the Food Bank.</p>
 *
 * <p>Deleting a food must not affect previously created
 * planned or recorded food portions, which retain
 * their stored nutritional snapshots.</p>
 */
public interface DeleteFoodDataAccessInterface {

    /**
     * Retrieves an existing food by its unique identifier.
     *
     * @param foodId the unique identifier of the food
     * @return the matching FoodItem, or null if no food
     *         exists with the specified identifier
     */
    FoodItem getFoodById(String foodId);

    /**
     * Removes an existing food from the repository.
     *
     * <p>Only the food identified by foodId should be
     * removed. Other food entries must remain unchanged.</p>
     *
     * <p>This method must not remove or modify previously
     * created planned or recorded food portions.</p>
     *
     * @param foodId the identifier of the food to delete
     * @throws IllegalArgumentException if the identifier
     *         is invalid or the food does not exist
     */
    void deleteFood(String foodId);
}