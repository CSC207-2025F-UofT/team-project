package use_case.food_bank.delete_food;

/**
 * Input data for the Delete Food use case.
 *
 * <p>Contains the unique identifier of the food
 * selected for deletion.</p>
 *
 * <p>This class transfers data from the controller
 * to the Delete Food interactor without depending
 * on Swing components or data access implementations.</p>
 *
 * <p>The interactor is responsible for validating
 * the identifier and checking whether the selected
 * food exists before deleting it.</p>
 */
public class DeleteFoodInputData {

    /** Unique identifier of the food to delete. */
    private final String foodId;

    /**
     * Constructs the input data for deleting a food.
     *
     * @param foodId unique identifier of the selected food
     */
    public DeleteFoodInputData(String foodId) {
        this.foodId = foodId;
    }

    /**
     * Returns the identifier of the food to delete.
     *
     * @return unique food identifier
     */
    public String getFoodId() {
        return foodId;
    }
}
