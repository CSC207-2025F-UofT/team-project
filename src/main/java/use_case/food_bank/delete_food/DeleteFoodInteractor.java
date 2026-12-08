package use_case.food_bank.delete_food;

import entity.FoodItem;

import java.io.UncheckedIOException;
import java.util.Objects;

/**
 * Interactor implementing the Delete Food use case.
 *
 * <p>Validates the selected food identifier and coordinates
 * removal of an existing food from the Food Bank through
 * the data access interface.</p>
 *
 * <p>The interactor verifies that the food exists before
 * deletion and reports the result through the output
 * boundary.</p>
 *
 * <p>Deleting a food removes it from the Food Bank but
 * does not modify previously created planned or recorded
 * food portions. These portions retain their previously
 * stored nutritional snapshots.</p>
 *
 * <p>This class contains no Swing or database-specific
 * implementation details.</p>
 */
public class DeleteFoodInteractor
        implements DeleteFoodInputBoundary {

    /** Data access interface for retrieving and deleting foods. */
    private final DeleteFoodDataAccessInterface dataAccess;

    /** Output boundary for reporting deletion results. */
    private final DeleteFoodOutputBoundary presenter;

    /**
     * Constructs the Delete Food interactor.
     *
     * @param dataAccess interface for retrieving and deleting foods
     * @param presenter output boundary for reporting results
     * @throws NullPointerException if either dependency is null
     */
    public DeleteFoodInteractor(
            DeleteFoodDataAccessInterface dataAccess,
            DeleteFoodOutputBoundary presenter) {

        this.dataAccess = Objects.requireNonNull(
                dataAccess, "Data access cannot be null.");

        this.presenter = Objects.requireNonNull(
                presenter, "Presenter cannot be null.");
    }

    /**
     * Executes a request to delete an existing food.
     *
     * <p>Validates the food identifier and verifies that
     * the selected food exists before attempting deletion.</p>
     *
     * <p>The food's ID and name are retrieved before removal
     * so they can be included in the successful output data.</p>
     *
     * <p>If validation or persistence fails, the interactor
     * reports the failure through the output boundary.</p>
     *
     * @param inputData request identifying the food to delete
     */
    @Override
    public void execute(DeleteFoodInputData inputData) {

        // Validate the input object.
        if (inputData == null) {
            presenter.prepareFailView(
                    "Food information is required.");
            return;
        }

        // Validate the selected food identifier.
        String foodId = inputData.getFoodId();

        if (foodId == null || foodId.isBlank()) {
            presenter.prepareFailView(
                    "Please select a food to delete.");
            return;
        }

        try {
            // Retrieve the selected food before deletion.
            FoodItem existingFood =
                    dataAccess.getFoodById(foodId);

            if (existingFood == null) {
                presenter.prepareFailView(
                        "The selected food no longer exists.");
                return;
            }

            // Store the food's information for the success result.
            String deletedFoodId = existingFood.getId();
            String deletedFoodName = existingFood.getName();

            // Remove the food from the repository.
            dataAccess.deleteFood(deletedFoodId);

            // Report success only after persistence succeeds.
            presenter.prepareSuccessView(
                    new DeleteFoodOutputData(
                            deletedFoodId,
                            deletedFoodName));

        } catch (IllegalArgumentException exception) {
            // Handle validation and repository errors.
            presenter.prepareFailView(
                    exception.getMessage());

        } catch (UncheckedIOException exception) {
            // Handle failures when deleting from persistent storage.
            // Do not expose filesystem paths or technical details.
            presenter.prepareFailView(
                    "Unable to delete the food. "
                            + "Please check your storage and try again.");
        }
    }
}