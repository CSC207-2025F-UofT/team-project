package api;

/**
 * Defines the methods that an APICall class must implement to make calls to external APIs.
 */
public interface APICallBoundary {

    /**
     * Executes the search with the loaded query.
     */
    public String execute();
}
