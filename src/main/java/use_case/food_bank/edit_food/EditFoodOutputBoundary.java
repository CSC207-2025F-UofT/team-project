package use_case.food_bank.edit_food;

/**
 * Output boundary for the Edit Food use case.
 *
 * <p>Defines how the Edit Food interactor reports successful
 * operations and failures to the interface adapter layer.</p>
 *
 * <p>This interface belongs to the use-case layer.
 * The EditFoodPresenter implements it, allowing the
 * interactor to remain independent of presentation
 * details, Swing components, and view models.</p>
 *
 * <p>The interactor communicates through this abstraction
 * rather than referencing the presenter implementation
 * directly, following the Dependency Inversion Principle.</p>
 */
public interface EditFoodOutputBoundary {

    /**
     * Prepares the successful result of editing a food.
     *
     * <p>Called after the updated food has been validated
     * and successfully persisted.</p>
     *
     * <p>The output data contains the updated food's
     * unchanged ID, name, and nutritional values per
     * 100 grams.</p>
     *
     * @param outputData the successfully updated food information
     */
    void prepareSuccessView(EditFoodOutputData outputData);

    /**
     * Reports a failed Edit Food operation.
     *
     * <p>Called when the requested edit cannot be completed,
     * such as when the food does not exist, its name conflicts
     * with another food, nutritional values are invalid,
     * or persistence fails.</p>
     *
     * <p>The presenter is responsible for converting the error
     * into presentation state for the Edit Food dialog.</p>
     *
     * @param errorMessage a description of why the edit failed
     */
    void prepareFailView(String errorMessage);
}
