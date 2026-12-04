package interface_adapter.food_bank.edit_food;

import java.util.Objects;

import use_case.food_bank.edit_food.EditFoodInputBoundary;
import use_case.food_bank.edit_food.EditFoodInputData;

/**
 * Controller for the Edit Food use case.
 *
 * <p>Receives updated food information from the presentation
 * layer and delegates the request to the Edit Food interactor
 * through its input boundary.</p>
 *
 * <p>This controller does not perform business validation,
 * access the food repository, or modify FoodItem entities
 * directly. Those responsibilities belong to the interactor.</p>
 *
 * <p>All nutritional values are expressed per 100 grams.</p>
 */
public class EditFoodController {

    private final EditFoodInputBoundary interactor;

    /**
     * Constructs an Edit Food controller.
     *
     * @param interactor the Edit Food input boundary
     * @throws NullPointerException if the interactor is null
     */
    public EditFoodController(EditFoodInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(
                interactor, "Edit Food interactor cannot be null.");
    }

    /**
     * Submits a request to update an existing food item.
     *
     * <p>Creates an immutable input data object and forwards
     * it to the Edit Food use case.</p>
     *
     * <p>The food ID identifies the existing food and must
     * remain unchanged during editing.</p>
     *
     * @param foodId identifier of the food being edited
     * @param name updated food name
     * @param calories updated calories per 100 grams
     * @param protein updated protein per 100 grams
     * @param carbs updated carbohydrates per 100 grams
     * @param fat updated fat per 100 grams
     */
    public void execute(
            String foodId,
            String name,
            double calories,
            double protein,
            double carbs,
            double fat) {

        EditFoodInputData inputData = new EditFoodInputData(
                foodId,
                name,
                calories,
                protein,
                carbs,
                fat);

        interactor.execute(inputData);
    }
}
