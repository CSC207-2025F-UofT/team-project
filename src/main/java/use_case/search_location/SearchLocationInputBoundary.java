package use_case.search_location;

/**
 * Input boundary for the Search Location step of tagging a journal entry with a location.
 */
public interface SearchLocationInputBoundary {

    /**
     * Looks up the place the user typed and draws it on a map.
     * @param inputData what the user typed
     */
    void execute(SearchLocationInputData inputData);
}
