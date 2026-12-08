package use_case.food_bank.delete_food;

/**
 * Output boundary for the Delete Food use case.
 *
 * <p>Defines the methods used by the Delete Food interactor
 * to communicate successful and unsuccessful deletion results.</p>
 *
 * <p>The interactor depends on this interface rather than
 * a concrete presenter implementation, following the
 * Dependency Inversion Principle.</p>
 *
 * <p>The presenter implements this interface and converts
 * the use case results into presentation state that can
 * be observed by the user interface.</p>
 */
public interface DeleteFoodOutputBoundary {

    /**
     * Prepares the presentation state after a food
     * has been successfully deleted.
     *
     * @param outputData information about the deleted food,
     *                   including its identifier and name
     */
    void prepareSuccessView(DeleteFoodOutputData outputData);

    /**
     * Prepares the presentation state when a food
     * cannot be deleted.
     *
     * @param errorMessage description of why the
     *                     deletion could not be completed
     */
    void prepareFailView(String errorMessage);
}
