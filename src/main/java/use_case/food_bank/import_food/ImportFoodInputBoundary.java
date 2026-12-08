package use_case.food_bank.import_food;

/**
 * Input boundary for the Import Food use case.
 *
 * <p>Defines the operation available to the controller
 * for searching foods in an external nutritional database.</p>
 *
 * <p>The implementation is responsible for validating the
 * search request, delegating the search to an external
 * food data access interface, and reporting results through
 * the corresponding output boundary.</p>
 *
 * <p>This interface separates the controller from the
 * concrete interactor implementation, following the
 * Dependency Inversion Principle.</p>
 *
 * <p>Importing a selected food into the local Food Bank
 * is handled separately by the existing Add Food use case.</p>
 */
public interface ImportFoodInputBoundary {

    /**
     * Executes an external food search request.
     *
     * <p>Results and failures are communicated through
     * the Import Food output boundary rather than returned
     * directly to the controller.</p>
     *
     * @param inputData input containing the food search query
     */
    void execute(ImportFoodInputData inputData);
}