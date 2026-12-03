package use_case.search_location;

/**
 * The place the user typed into the Location field.
 */
public class SearchLocationInputData {
    private final String query;

    /**
     * Creates the input data.
     * @param query what the user typed, such as "CN Tower, Toronto"
     */
    public SearchLocationInputData(String query) {
        this.query = query;
    }

    public String getQuery() {
        return query;
    }
}
