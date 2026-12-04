package interface_adapter.food_bank.import_food;

import use_case.food_bank.import_food.ImportFoodInputBoundary;
import use_case.food_bank.import_food.ImportFoodInputData;

/**
 * Controller for the Import Food use case.
 *
 * <p>Receives external food search requests from the
 * presentation layer and delegates them to the
 * Import Food input boundary.</p>
 *
 * <p>Converts the user's search query into an
 * {@link ImportFoodInputData} object before executing
 * the use case.</p>
 *
 * <p>This controller does not perform query validation,
 * communicate with external APIs, or directly modify
 * the local Food Bank. Those responsibilities belong
 * to the use-case and data access layers.</p>
 *
 * <p>The controller depends on
 * {@link ImportFoodInputBoundary} rather than the concrete
 * interactor, following the Dependency Inversion Principle.</p>
 */
public class ImportFoodController {

    /** Input boundary for executing external food searches. */
    private final ImportFoodInputBoundary interactor;

    /**
     * Constructs the Import Food controller.
     *
     * @param interactor input boundary for the Import Food use case
     * @throws IllegalArgumentException if the input boundary is null
     */
    public ImportFoodController(ImportFoodInputBoundary interactor) {

        if (interactor == null) {
            throw new IllegalArgumentException(
                    "Import Food input boundary cannot be null.");
        }

        this.interactor = interactor;
    }

    /**
     * Requests an external food search using the supplied query.
     *
     * <p>The query is passed to the interactor without
     * modification. Validation and normalization are handled
     * by the use case itself.</p>
     *
     * <p>Results are communicated through the output boundary
     * and presenter rather than returned by this method.</p>
     *
     * @param query food name or keywords entered by the user
     */
    public void execute(String query) {

        ImportFoodInputData inputData =
                new ImportFoodInputData(query);

        interactor.execute(inputData);
    }
}