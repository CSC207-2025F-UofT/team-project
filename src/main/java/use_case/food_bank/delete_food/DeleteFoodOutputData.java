package use_case.food_bank.delete_food;

/**
 * Output data for the Delete Food use case.
 *
 * <p>Contains information about a food item that
 * has been successfully deleted from the Food Bank.</p>
 *
 * <p>This class transfers the deletion result from
 * the interactor to the presenter without depending
 * on Swing components or data access implementations.</p>
 *
 * <p>The deleted food's ID and name are preserved
 * in the output data so the presenter can generate
 * an appropriate success message.</p>
 */
public class DeleteFoodOutputData {

    /** Unique identifier of the deleted food. */
    private final String foodId;

    /** Name of the deleted food. */
    private final String name;

    /**
     * Constructs the output data for a successful deletion.
     *
     * @param foodId unique identifier of the deleted food
     * @param name name of the deleted food
     */
    public DeleteFoodOutputData(String foodId, String name) {
        this.foodId = foodId;
        this.name = name;
    }

    /**
     * Returns the identifier of the deleted food.
     *
     * @return unique food identifier
     */
    public String getFoodId() {
        return foodId;
    }

    /**
     * Returns the name of the deleted food.
     *
     * @return deleted food name
     */
    public String getName() {
        return name;
    }
}
