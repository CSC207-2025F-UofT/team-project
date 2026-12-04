package use_case.food_bank.edit_food;

import entity.FoodItem;
import entity.NutritionTotals;

import java.io.UncheckedIOException;
import java.util.Objects;

/**
 * Interactor implementing the Edit Food use case.
 *
 * <p>Validates the user's updated food information and
 * coordinates changes to an existing FoodItem through
 * the food data access interface.</p>
 *
 * <p>The interactor preserves the food's unique identifier
 * and enforces case-insensitive name uniqueness.</p>
 *
 * <p>FoodItem and NutritionTotals are immutable, so editing
 * creates a replacement FoodItem rather than modifying
 * an existing entity in place.</p>
 *
 * <p>Previously created FoodPortion objects retain their
 * nutritional snapshots and are not affected by changes
 * to the Food Bank.</p>
 *
 * <p>This class contains no Swing or database-specific
 * implementation details.</p>
 */
public class EditFoodInteractor
        implements EditFoodInputBoundary {

    private final EditFoodDataAccessInterface dataAccess;
    private final EditFoodOutputBoundary presenter;

    /**
     * Constructs an Edit Food interactor.
     *
     * @param dataAccess interface used to retrieve and update foods
     * @param presenter output boundary for reporting results
     * @throws NullPointerException if either dependency is null
     */
    public EditFoodInteractor(
            EditFoodDataAccessInterface dataAccess,
            EditFoodOutputBoundary presenter) {

        this.dataAccess = Objects.requireNonNull(
                dataAccess, "Data access cannot be null.");

        this.presenter = Objects.requireNonNull(
                presenter, "Presenter cannot be null.");
    }

    /**
     * Executes a request to edit an existing food.
     *
     * <p>Performs input validation before making any changes
     * to the repository. The updated food retains its original
     * ID, and duplicate names are rejected.</p>
     *
     * <p>If validation or persistence fails, the interactor
     * reports the failure through the output boundary.</p>
     *
     * @param inputData the user's requested changes
     */
    @Override
    public void execute(EditFoodInputData inputData) {

        // Validate the input object.
        if (inputData == null) {
            presenter.prepareFailView(
                    "Food information is required.");
            return;
        }

        // Validate the identifier of the food being edited.
        String foodId = inputData.getFoodId();

        if (foodId == null || foodId.isBlank()) {
            presenter.prepareFailView(
                    "Please select a food to edit.");
            return;
        }

        // Normalize the updated food name.
        String name = inputData.getName();

        if (name == null || name.isBlank()) {
            presenter.prepareFailView(
                    "Food name cannot be empty.");
            return;
        }

        name = name.trim();

        // Retrieve the requested nutritional values.
        double calories = inputData.getCalories();
        double protein = inputData.getProtein();
        double carbs = inputData.getCarbs();
        double fat = inputData.getFat();

        // Reject NaN, infinity, and negative nutritional values.
        if (!isValidNutrition(
                calories, protein, carbs, fat)) {

            presenter.prepareFailView(
                    "Nutritional values must be finite "
                            + "and non-negative.");
            return;
        }

        try {
            // Verify that the selected food still exists.
            FoodItem existingFood =
                    dataAccess.getFoodById(foodId);

            if (existingFood == null) {
                presenter.prepareFailView(
                        "The selected food no longer exists.");
                return;
            }

            // Prevent collisions with other food names.
            if (dataAccess.existsByNameExcludingId(
                    name, foodId)) {

                presenter.prepareFailView(
                        "Another food already uses this name.");
                return;
            }

            // Construct updated nutritional information.
            NutritionTotals updatedNutrition =
                    new NutritionTotals(
                            calories,
                            protein,
                            carbs,
                            fat);

            // Preserve the existing ID.
            FoodItem updatedFood = new FoodItem(
                    existingFood.getId(),
                    name,
                    updatedNutrition);

            // Persist the replacement food.
            dataAccess.updateFood(updatedFood);

            // Report success only after persistence succeeds.
            presenter.prepareSuccessView(
                    new EditFoodOutputData(
                            updatedFood.getId(),
                            updatedFood.getName(),
                            updatedNutrition.getCalories(),
                            updatedNutrition.getProtein(),
                            updatedNutrition.getCarbs(),
                            updatedNutrition.getFat()));

        } catch (IllegalArgumentException exception) {
            // Handle validation and repository errors.
            presenter.prepareFailView(
                    exception.getMessage());

        } catch (UncheckedIOException exception) {
            // Handle persistent storage failures without
            // exposing low-level filesystem details.
            presenter.prepareFailView(
                    "Unable to update the food. "
                            + "Please check your storage and try again.");
        }
    }

    /**
     * Checks that all nutritional values are finite and
     * non-negative.
     *
     * <p>Zero is allowed for any nutritional value.</p>
     *
     * @param calories calorie value
     * @param protein protein value
     * @param carbs carbohydrate value
     * @param fat fat value
     * @return true if all values are valid; false otherwise
     */
    private boolean isValidNutrition(
            double calories,
            double protein,
            double carbs,
            double fat) {

        return Double.isFinite(calories)
                && calories >= 0
                && Double.isFinite(protein)
                && protein >= 0
                && Double.isFinite(carbs)
                && carbs >= 0
                && Double.isFinite(fat)
                && fat >= 0;
    }
}