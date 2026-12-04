package use_case.food_bank.import_food;

/**
 * Output boundary for the Import Food use case.
 *
 * <p>Defines how the interactor communicates the results
 * of an external food search to the presentation layer.</p>
 *
 * <p>The interactor depends on this interface rather than
 * a concrete presenter, following the Dependency
 * Inversion Principle.</p>
 *
 * <p>Successful searches are represented by
 * {@link ImportFoodOutputData}, which contains matching
 * foods and their nutritional information per 100 grams.</p>
 *
 * <p>Search failures are communicated separately so that
 * the presenter can distinguish an API error from a
 * successful search that returned no matching foods.</p>
 *
 * <p>This interface does not depend on Swing components,
 * view models, or external API implementations.</p>
 */
public interface ImportFoodOutputBoundary {

    /**
     * Presents the results of a successful external food search.
     *
     * <p>The output data may contain an empty list when the
     * external database returns no matching foods.</p>
     *
     * @param outputData matching external foods
     */
    void prepareSuccessView(ImportFoodOutputData outputData);

    /**
     * Presents a failure encountered during an external
     * food search.
     *
     * <p>Failures may include invalid search queries,
     * unavailable external services, or errors while
     * processing the external API response.</p>
     *
     * @param errorMessage description of the failure
     */
    void prepareFailView(String errorMessage);
}