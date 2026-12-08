package interface_adapter.food_bank.delete_food;

import use_case.food_bank.delete_food.DeleteFoodInputBoundary;
import use_case.food_bank.delete_food.DeleteFoodInputData;

import java.util.Objects;

/**
 * Controller for the Delete Food use case.
 *
 * <p>Receives deletion requests from the presentation
 * layer and delegates them to the Delete Food interactor
 * through its input boundary.</p>
 *
 * <p>This controller does not perform business validation,
 * access the food repository, or delete FoodItem entities
 * directly. Those responsibilities belong to the interactor.</p>
 *
 * <p>The food ID identifies the existing food selected
 * by the user for deletion.</p>
 */
public class DeleteFoodController {

    /** Input boundary responsible for executing the use case. */
    private final DeleteFoodInputBoundary interactor;

    /**
     * Constructs a Delete Food controller.
     *
     * @param interactor the Delete Food input boundary
     * @throws NullPointerException if the interactor is null
     */
    public DeleteFoodController(DeleteFoodInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(
                interactor, "Delete Food interactor cannot be null.");
    }

    /**
     * Submits a request to delete an existing food item.
     *
     * <p>Creates an input data object containing the selected
     * food's unique identifier and forwards it to the
     * Delete Food use case.</p>
     *
     * <p>Validation of the identifier and verification
     * that the food exists are handled by the interactor.</p>
     *
     * @param foodId unique identifier of the food to delete
     */
    public void execute(String foodId) {
        DeleteFoodInputData inputData =
                new DeleteFoodInputData(foodId);

        interactor.execute(inputData);
    }
}