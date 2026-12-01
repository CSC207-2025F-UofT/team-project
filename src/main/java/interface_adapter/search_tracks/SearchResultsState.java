package interface_adapter.search_tracks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The State for the Search Results View.
 */
public class SearchResultsState {

    private List<SearchResultRow> results = Collections.emptyList();
    private String message = "";

    public SearchResultsState(SearchResultsState copy) {
        results = copy.results;
        message = copy.message;
    }

    public SearchResultsState() {
    }

    /**
     * Returns the rows to display, most relevant first.
     *
     * @return an unmodifiable list of rows
     */
    public List<SearchResultRow> getResults() {
        return results;
    }

    public void setResults(List<SearchResultRow> results) {
        this.results = Collections.unmodifiableList(new ArrayList<>(results));
    }

    /**
     * Returns the line shown above the results: a summary, a "no results" note, or an error.
     *
     * @return the message, or "" if there is nothing to show
     */
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
