package use_case.food_bank.import_food;

import java.io.IOException;
import java.util.List;

/**
 * Interactor implementing the Import Food use case.
 *
 * <p>Handles requests to search for foods in an external
 * nutritional database.</p>
 *
 * <p>The interactor validates user input, delegates external
 * searching to a data access interface, and communicates
 * search results through an output boundary.</p>
 *
 * <p>This implementation follows Clean Architecture by
 * depending only on abstractions defined in the use-case
 * layer. It does not directly depend on Swing components,
 * HTTP clients, JSON libraries, or a specific nutritional
 * database provider.</p>
 *
 * <p>Searching for external foods does not modify the local
 * Food Bank. Saving a selected search result is handled
 * separately by the existing Add Food use case.</p>
 */
public final class ImportFoodInteractor
        implements ImportFoodInputBoundary {

    /** Data access boundary for external nutritional searches. */
    private final ExternalFoodDataAccessInterface dataAccess;

    /** Output boundary for presenting search results and failures. */
    private final ImportFoodOutputBoundary presenter;

    /**
     * Constructs the Import Food interactor.
     *
     * @param dataAccess external food search data access interface
     * @param presenter output boundary for search results
     * @throws IllegalArgumentException if a dependency is null
     */
    public ImportFoodInteractor(
            ExternalFoodDataAccessInterface dataAccess,
            ImportFoodOutputBoundary presenter) {

        if (dataAccess == null || presenter == null) {
            throw new IllegalArgumentException(
                    "Import Food dependencies cannot be null.");
        }

        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    /**
     * Executes an external food search.
     *
     * <p>The search query must contain at least one
     * non-whitespace character. Leading and trailing
     * whitespace is removed before searching.</p>
     *
     * <p>A successful search returns matching foods through
     * the presenter. An empty result list indicates that
     * the search succeeded but found no matching foods.</p>
     *
     * <p>External service failures and interrupted requests
     * are reported through the failure output boundary.</p>
     *
     * @param inputData input containing the search query
     */
    @Override
    public void execute(ImportFoodInputData inputData) {

        // Validate the input data.
        if (inputData == null) {
            presenter.prepareFailView(
                    "Search information cannot be null.");
            return;
        }

        String query = inputData.getQuery();

        // Reject missing or whitespace-only queries.
        if (query == null || query.trim().isEmpty()) {
            presenter.prepareFailView(
                    "Please enter a food name to search.");
            return;
        }

        // Normalize surrounding whitespace.
        String normalizedQuery = query.trim();

        try {
            // Search through the external data access boundary.
            List<ExternalFoodSearchResult> foods =
                    dataAccess.searchFoods(normalizedQuery);

            // A null response violates the data access contract.
            if (foods == null) {
                presenter.prepareFailView(
                        "The nutritional database returned "
                                + "an invalid response.");
                return;
            }

            // Prepare successful output, including empty results.
            ImportFoodOutputData outputData =
                    new ImportFoodOutputData(foods);

            presenter.prepareSuccessView(outputData);
        }
        catch (IOException exception) {
            // Report external API or connection failures.
            presenter.prepareFailView(
                    "Unable to search the nutritional database. "
                            + "Please try again later.");
        }
        catch (InterruptedException exception) {
            // Preserve the thread's interrupted status.
            Thread.currentThread().interrupt();

            presenter.prepareFailView(
                    "The food search was interrupted.");
        }
    }
}