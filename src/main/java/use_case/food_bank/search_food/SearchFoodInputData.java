package use_case.food_bank.search_food;

/**
 * Input data for the Search Food use case.
 *
 * <p>Encapsulates the search query provided by the user.
 * The Search Food interactor uses this query to find
 * matching food items in the personal food bank.
 *
 * <p>Search matching is case-insensitive and supports
 * partial food names. An empty query represents a request
 * to display all foods.
 *
 * <p>This class only stores input data and does not
 * perform searching or access the food repository.
 */
public class SearchFoodInputData {

    /** Search query entered by the user. */
    private final String query;

    /**
     * Constructs the input data for a food search.
     *
     * <p>A null query is converted to an empty string.
     * Whitespace normalization and name matching are
     * handled by the Search Food interactor.
     *
     * @param query food name or partial name to search for
     */
    public SearchFoodInputData(String query) {
        this.query = query == null ? "" : query;
    }

    /**
     * Returns the search query.
     *
     * @return the original search query, or an empty string
     *         if the supplied query was null
     */
    public String getQuery() {
        return query;
    }
}
