package api;

/**
 * Defines the methods that a HorizonsCall class must implement to make calls to NASA's Horizons API.
 */
public interface HorizonsCallBoundary {

    /**
     * Executes the search with the given searchQuery.
     * @param searchQuery The query command to be sent as a search to the Horizons API.
     * @return The string of text returned by the Horizons API.
     */
    public String execute(String searchQuery);
}
