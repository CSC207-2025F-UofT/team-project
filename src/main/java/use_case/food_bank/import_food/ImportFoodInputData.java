package use_case.food_bank.import_food;

/**
 * Input data for the Import Food use case.
 *
 * <p>Encapsulates the food name or search keywords entered
 * by the user when searching an external nutritional
 * database.</p>
 *
 * <p>This class is independent of Swing components,
 * external API implementations, and persistence details.</p>
 *
 * <p>The input data is immutable. Validation of the search
 * query is performed by the Import Food interactor rather
 * than by this class.</p>
 */
public final class ImportFoodInputData {

    /** Food name or keywords entered by the user. */
    private final String query;

    /**
     * Constructs an Import Food search request.
     *
     * @param query food name or search keywords
     */
    public ImportFoodInputData(String query) {
        this.query = query;
    }

    /**
     * Returns the user's search query.
     *
     * <p>The original value is preserved so that the
     * interactor can handle null, blank, or whitespace-only
     * queries according to the use case's business rules.</p>
     *
     * @return search query, which may be null
     */
    public String getQuery() {
        return query;
    }
}