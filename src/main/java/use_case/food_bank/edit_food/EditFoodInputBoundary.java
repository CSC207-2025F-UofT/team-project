package use_case.food_bank.edit_food;

/**
 * Input boundary for the Edit Food use case.
 *
 * <p>Defines the operation available to the interface adapter layer
 * for updating an existing food item.</p>
 *
 * <p>The EditFoodController depends on this interface rather than
 * directly on the EditFoodInteractor, following the Dependency
 * Inversion Principle.</p>
 *
 * <p>The implementation is responsible for validating the input,
 * checking food existence and name uniqueness, and persisting
 * updates through the EditFoodDataAccessInterface.</p>
 */
public interface EditFoodInputBoundary {

    /**
     * Executes the Edit Food use case.
     *
     * <p>Updates the name and nutritional values of an existing
     * food while preserving its unique identifier.</p>
     *
     * <p>Invalid requests and persistence failures should be
     * reported through the output boundary rather than
     * modifying the existing food.</p>
     *
     * @param inputData the requested food updates
     */
    void execute(EditFoodInputData inputData);
}