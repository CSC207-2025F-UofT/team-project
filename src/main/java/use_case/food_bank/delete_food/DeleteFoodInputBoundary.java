package use_case.food_bank.delete_food;

/**
 * Input boundary for the Delete Food use case.
 *
 * <p>Defines the operation that the Delete Food
 * interactor must implement.</p>
 *
 * <p>The controller depends on this interface rather
 * than the concrete interactor implementation, following
 * the Dependency Inversion Principle.</p>
 *
 * <p>Business validation and food deletion are handled
 * by the interactor, not by this interface.</p>
 */
public interface DeleteFoodInputBoundary {

    /**
     * Executes the Delete Food use case.
     *
     * @param inputData input data containing the unique
     *                  identifier of the food to delete
     */
    void execute(DeleteFoodInputData inputData);
}
